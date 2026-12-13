//! Minimal external client used to exercise plugin player events on a running
//! Pumpkin server. It reuses Pumpkin's own protocol implementation so the
//! packet layout always matches the server build.

use std::{
    net::SocketAddr,
    time::{Duration, Instant},
};

use bytes::Bytes;
use pumpkin_data::packet::CURRENT_MC_VERSION;
use pumpkin_protocol::{
    ClientPacket, ConnectionState, RawPacket, ServerPacket,
    codec::var_int::VarInt,
    java::{
        client::{
            config::{CFinishConfig, CKnownPacks},
            login::CLoginSuccess,
            play::{CLogin, CPlayerPosition},
        },
        packet_decoder::TCPNetworkDecoder,
        packet_encoder::TCPNetworkEncoder,
        server::{
            config::{SAcknowledgeFinishConfig, SClientInformationConfig, SKnownPacks},
            handshake::SHandShake,
            login::{SLoginAcknowledged, SLoginStart},
            play::{SChatCommand, SChatMessage, SConfirmTeleport, SPlayerLoaded, SPlayerPosition},
        },
    },
    packet::MultiVersionJavaPacket,
    ser::NetworkWriteExt,
};
use pumpkin_util::math::vector3::Vector3;
use tokio::{
    io::{AsyncRead, AsyncWrite, BufReader, BufWriter},
    net::TcpStream,
    time::timeout,
};
use uuid::Uuid;

const PACKET_TIMEOUT: Duration = Duration::from_secs(20);

struct Bot<R, W>
where
    R: AsyncRead + Unpin,
    W: AsyncWrite + Unpin,
{
    reader: TCPNetworkDecoder<BufReader<R>>,
    writer: TCPNetworkEncoder<BufWriter<W>>,
    position: Vector3<f64>,
}

impl<R, W> Bot<R, W>
where
    R: AsyncRead + Unpin,
    W: AsyncWrite + Unpin,
{
    async fn send_packet<P: ClientPacket + MultiVersionJavaPacket>(
        &mut self,
        packet: &P,
    ) -> Result<(), String> {
        let packet_id = P::to_id(CURRENT_MC_VERSION);
        let mut buf = Vec::new();
        buf.write_var_int(&VarInt(packet_id))
            .map_err(|err| format!("write packet id: {err:?}"))?;
        packet
            .write_packet_data(&mut buf, &CURRENT_MC_VERSION)
            .map_err(|err| format!("serialize packet {packet_id}: {err:?}"))?;
        self.writer
            .write_packet(Bytes::from(buf))
            .await
            .map_err(|err| format!("write packet: {err}"))?;
        self.writer
            .flush()
            .await
            .map_err(|err| format!("flush packet: {err}"))
    }

    async fn next_packet(&mut self) -> Result<RawPacket, String> {
        match timeout(PACKET_TIMEOUT, self.reader.get_raw_packet()).await {
            Ok(Ok(packet)) => Ok(packet),
            Ok(Err(err)) => Err(format!("packet decode error: {err}")),
            Err(_) => Err("timed out waiting for packet".to_string()),
        }
    }

    async fn join(&mut self, port: u16, name: &str) -> Result<(), String> {
        self.send_packet(&SHandShake {
            protocol_version: VarInt(CURRENT_MC_VERSION.protocol_version()),
            server_address: "127.0.0.1".into(),
            server_port: port,
            next_state: ConnectionState::Login,
        })
        .await?;

        self.send_packet(&SLoginStart {
            name: name.into(),
            uuid: Uuid::new_v4(),
        })
        .await?;

        let login_success_id = CLoginSuccess::to_id(CURRENT_MC_VERSION);
        loop {
            let pkt = self.next_packet().await?;
            if pkt.id == login_success_id {
                break;
            }
        }

        self.send_packet(&SLoginAcknowledged).await?;

        self.send_packet(&SClientInformationConfig {
            locale: "en_us",
            view_distance: 2,
            chat_mode: VarInt(0),
            chat_colors: true,
            skin_parts: 0x7F,
            main_hand: VarInt(1),
            text_filtering: false,
            server_listing: true,
        })
        .await?;

        let known_packs_id = CKnownPacks::to_id(CURRENT_MC_VERSION);
        let finish_config_id = CFinishConfig::to_id(CURRENT_MC_VERSION);
        loop {
            let pkt = self.next_packet().await?;
            if pkt.id == known_packs_id {
                self.send_packet(&SKnownPacks {
                    known_packs: Vec::new(),
                })
                .await?;
            } else if pkt.id == finish_config_id {
                self.send_packet(&SAcknowledgeFinishConfig).await?;
                break;
            }
        }

        let play_login_id = CLogin::to_id(CURRENT_MC_VERSION);
        let player_pos_id = CPlayerPosition::to_id(CURRENT_MC_VERSION);
        let mut saw_play_login = false;
        let mut saw_initial_pos = false;

        while !(saw_play_login && saw_initial_pos) {
            let pkt = self.next_packet().await?;
            if pkt.id == play_login_id {
                saw_play_login = true;
            } else if pkt.id == player_pos_id {
                let mut slice = &pkt.payload[..];
                let pos = CPlayerPosition::read(&mut slice, &CURRENT_MC_VERSION)
                    .map_err(|err| format!("read CPlayerPosition: {err}"))?;
                self.position = pos.position;
                self.send_packet(&SConfirmTeleport {
                    teleport_id: pos.teleport_id,
                    position: pos.position,
                    yaw: pos.yaw,
                    pitch: pos.pitch,
                })
                .await?;
                self.send_packet(&SPlayerLoaded).await?;
                saw_initial_pos = true;
            }
        }

        Ok(())
    }
}

fn printable_strings(payload: &[u8]) -> Vec<String> {
    let mut out = Vec::new();
    let mut current = String::new();
    for &byte in payload {
        if byte.is_ascii_graphic() || byte == b' ' {
            current.push(byte as char);
        } else {
            if current.len() >= 4 {
                out.push(current.clone());
            }
            current.clear();
        }
    }
    if current.len() >= 4 {
        out.push(current);
    }
    out
}

#[tokio::main]
async fn main() {
    let addr: SocketAddr = std::env::args()
        .nth(1)
        .unwrap_or_else(|| "127.0.0.1:25589".to_string())
        .parse()
        .expect("usage: j2kt-external-bot <addr> [name]");
    let name = std::env::args()
        .nth(2)
        .unwrap_or_else(|| "j2kt-tester".to_string());
    let command = std::env::args()
        .nth(3)
        .unwrap_or_else(|| "j2ktcore".to_string());

    let stream = TcpStream::connect(addr)
        .await
        .unwrap_or_else(|err| panic!("connect {addr}: {err}"));
    let _ = stream.set_nodelay(true);
    let (read_half, write_half) = stream.into_split();

    let mut bot = Bot {
        reader: TCPNetworkDecoder::new(BufReader::new(read_half)),
        writer: TCPNetworkEncoder::new(BufWriter::new(write_half)),
        position: Vector3::new(0.0, 0.0, 0.0),
    };

    println!("connecting to {addr} as {name}");
    if let Err(err) = bot.join(addr.port(), &name).await {
        eprintln!("join failed: {err}");
        std::process::exit(1);
    }
    println!("joined");

    tokio::time::sleep(Duration::from_secs(1)).await;
    println!("sending chat !core");
    let _ = bot
        .send_packet(&SChatMessage {
            message: "!core",
            timestamp: 0,
            salt: 0,
            signature: None,
            message_count: VarInt(0),
            acknowledged: &[0, 0, 0],
            checksum: 0,
        })
        .await;

    tokio::time::sleep(Duration::from_secs(1)).await;
    println!("sending command /{command}");
    let _ = bot
        .send_packet(&SChatCommand {
            command: command.as_str(),
        })
        .await;

    // Send a position update so the server keeps the player entity alive.
    let _ = bot
        .send_packet(&SPlayerPosition {
            position: Vector3::new(0.0, 64.0, 0.0),
            collision: 1,
        })
        .await;

    let deadline = Instant::now() + Duration::from_secs(10);
    while Instant::now() < deadline {
        match timeout(Duration::from_secs(2), bot.next_packet()).await {
            Ok(Ok(pkt)) => {
                for line in printable_strings(&pkt.payload) {
                    if (pkt.id == 125 && line.contains(' '))
                        || line.contains("core")
                        || line.contains("Welcome")
                        || line.contains("chat command")
                        || line.contains("Use /")
                        || line.contains(name.as_str())
                    {
                        println!("packet {} text: {line}", pkt.id);
                    }
                }
            }
            Ok(Err(err)) => {
                eprintln!("read error: {err}");
                break;
            }
            Err(_) => {}
        }
    }

    println!("done");
}
