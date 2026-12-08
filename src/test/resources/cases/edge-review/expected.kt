package review

open class Account() {
    lateinit var name: String

    var age: Int = 0
        private set

    lateinit var id: String
        private set

    private var visits: Int = 7

    constructor(id: String, name: String, age: Int) : this() {
        this.id = id
        this.name = name
        this.age = age
    }

    open fun getLabel(): String {
        return name + "#" + id
    }

    open fun describe(): String {
        return name + " " + getLabel() + " " + this.age
    }

    open fun rename(name: String) {
        this.name = name.trim()
        visits++
    }

    internal open inner class Visit {
        internal open fun next(): Int {
            return visits + 1
        }

        internal open fun owner(): String {
            return this@Account.name
        }

    }

    companion object {
        @JvmStatic
        internal fun pairs(n: Int): Int {
            var total: Int = 0
            run {
                var i: Int = 0
                var j: Int = n
                while (i < j) {
                    total += i + j
                    i += 2
                    j--
                }
            }
            return total
        }

        @JvmStatic
        internal fun half(value: Any?): Int {
            if (!(value is Int)) {
                return -1
            }
            val number: Int = value
            return number / 2
        }

        @JvmStatic
        internal fun isNumber(value: Any?): Boolean {
            return value is Int
        }

        @JvmStatic
        internal fun count(vararg values: String): Int {
            return values.size
        }

        @JvmStatic
        internal fun safeDivide(a: Int, b: Int): Int {
            try {
                return a / b
            } catch (e: ArithmeticException) {
                return 0
            } catch (e: IllegalStateException) {
                return 0
            }
        }

        @JvmStatic
        internal fun ageOf(value: Any?): Int {
            val account: Account = value as Account
            return account.age + (value as Account).age
        }

        @JvmStatic
        internal fun upper(names: MutableList<String>): MutableList<String> {
            return names.asSequence().map(String::uppercase).toMutableList()
        }

        @JvmStatic
        internal fun joined(names: MutableList<String>): String {
            return names.asSequence().filter({ n -> !n.isEmpty() }).sorted().joinToString(", ")
        }

        @JvmStatic
        internal fun removeValue(): MutableList<Int?> {
            val list: MutableList<Int?> = mutableListOf()
            list.add(5)
            list.add(1)
            list.add(9)
            list.remove(1.toInt())
            list.removeAt(0)
            return list
        }

        @JvmStatic
        internal fun length(maybe: String?): Int {
            return if (maybe == null) 0 else maybe.length
        }

        @JvmStatic
        internal fun <T : Comparable<T>> max(items: MutableList<T>): T? {
            var best: T? = null
            for (item in items) {
                if (best == null || item.compareTo(best) > 0) {
                    best = item
                }
            }
            return best
        }

        @JvmStatic
        internal fun find(names: MutableList<String>, prefix: String): String? {
            for (name in names) {
                if (name.startsWith(prefix)) {
                    return name
                }
            }
            return null
        }

        @JvmStatic
        internal fun findLength(names: MutableList<String>): Int {
            return find(names, "a")!!.length
        }

        @JvmStatic
        internal fun names(accounts: MutableList<Account>): String {
            val name: (Account) -> String = Account::name
            val result: StringBuilder = StringBuilder()
            for (account in accounts) {
                account.name = account.name.trim()
                result.append(name(account)).append(account.getLabel()).append(account.id)
            }
            return result.toString()
        }

        @JvmStatic
        internal fun sameBox(a: Int?, b: Int?): Boolean {
            return a == b
        }

        @JvmStatic
        internal fun skipOdd(n: Int): Int {
            var total: Int = 0
            run {
                var i: Int = 0
                var j: Int = n
                var j2ktFirstPass = true
                while (true) {
                    if (j2ktFirstPass) {
                        j2ktFirstPass = false
                    } else {
                        i++
                        j--
                    }
                    if (!(i < j)) {
                        break
                    }
                    if (i % 2 == 1) {
                        continue
                    }
                    total += i
                }
            }
            return total
        }

        @JvmStatic
        internal fun grow(values: MutableList<Int?>): Int {
            var added: Int = 0
            run {
                var i: Int = 0
                while (i < values.size) {
                    if (values[i]!! > 1 && added < 3) {
                        values.add(values[i]!! - 1)
                        added++
                    }
                    i++
                }
            }
            return values.size
        }

        @JvmStatic
        internal fun lookup(values: MutableMap<String, String>, key: String): String {
            val value: String? = values[key]
            return value!!
        }

    }
}
