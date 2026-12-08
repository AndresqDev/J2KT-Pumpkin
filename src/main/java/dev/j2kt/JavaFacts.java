package dev.j2kt;

import com.github.javaparser.ast.Node;
import com.github.javaparser.ast.body.BodyDeclaration;
import com.github.javaparser.ast.body.ClassOrInterfaceDeclaration;
import com.github.javaparser.ast.body.EnumDeclaration;
import com.github.javaparser.ast.body.FieldDeclaration;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.body.Parameter;
import com.github.javaparser.ast.body.TypeDeclaration;
import com.github.javaparser.ast.body.VariableDeclarator;
import com.github.javaparser.ast.expr.AssignExpr;
import com.github.javaparser.ast.expr.BinaryExpr;
import com.github.javaparser.ast.expr.ConditionalExpr;
import com.github.javaparser.ast.expr.EnclosedExpr;
import com.github.javaparser.ast.expr.Expression;
import com.github.javaparser.ast.expr.FieldAccessExpr;
import com.github.javaparser.ast.expr.LambdaExpr;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.expr.NameExpr;
import com.github.javaparser.ast.expr.NullLiteralExpr;
import com.github.javaparser.ast.expr.ObjectCreationExpr;
import com.github.javaparser.ast.expr.VariableDeclarationExpr;
import com.github.javaparser.ast.stmt.BlockStmt;
import com.github.javaparser.ast.stmt.BreakStmt;
import com.github.javaparser.ast.stmt.ContinueStmt;
import com.github.javaparser.ast.stmt.ExpressionStmt;
import com.github.javaparser.ast.stmt.IfStmt;
import com.github.javaparser.ast.stmt.LocalClassDeclarationStmt;
import com.github.javaparser.ast.stmt.ReturnStmt;
import com.github.javaparser.ast.stmt.Statement;
import com.github.javaparser.ast.stmt.ThrowStmt;
import com.github.javaparser.ast.type.ClassOrInterfaceType;
import com.github.javaparser.resolution.declarations.ResolvedMethodDeclaration;
import com.github.javaparser.resolution.declarations.ResolvedReferenceTypeDeclaration;
import com.github.javaparser.resolution.types.ResolvedReferenceType;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Syntactic facts about Java source that the emitter and the type oracle must
 * agree on: which accessors become Kotlin properties, which methods can return
 * null, and which parameters are checked against null.
 */
final class JavaFacts {
    private static final Pattern GETTER = Pattern.compile("^get([A-Z_].*)$");
    private static final Pattern SETTER = Pattern.compile("^set([A-Z_].*)$");

    /**
     * A field exposed as a Kotlin property because its trivial getter (and
     * optionally its trivial setter) were folded into the declaration.
     *
     * @param visibility        Kotlin visibility of the property ("" for public)
     * @param setterVisibility  Kotlin visibility of the setter, or null when the
     *                          setter has the property's visibility
     */
    record Property(String name, VariableDeclarator field, MethodDeclaration getter, MethodDeclaration setter,
                    String visibility, String setterVisibility) {
    }

    private final Map<TypeDeclaration<?>, Map<String, Property>> cache = new IdentityHashMap<>();

    /** Properties declared by a class or enum, keyed by field name. */
    Map<String, Property> properties(TypeDeclaration<?> type) {
        Map<String, Property> cached = cache.get(type);
        if (cached != null) {
            return cached;
        }
        Map<String, Property> result = computeProperties(type);
        cache.put(type, result);
        return result;
    }

    /** The property a converted getter or setter stands for, if the method was folded into one. */
    Optional<Property> propertyFor(MethodDeclaration method) {
        if (!(method.getParentNode().orElse(null) instanceof TypeDeclaration<?> type)) {
            return Optional.empty();
        }
        for (Property property : properties(type).values()) {
            if (property.getter() == method || property.setter() == method) {
                return Optional.of(property);
            }
        }
        return Optional.empty();
    }

    private Map<String, Property> computeProperties(TypeDeclaration<?> type) {
        boolean eligible = (type instanceof ClassOrInterfaceDeclaration declaration && !declaration.isInterface())
                || type instanceof EnumDeclaration;
        if (!eligible) {
            return Map.of();
        }
        Map<String, Property> result = new LinkedHashMap<>();
        for (MethodDeclaration getter : type.getMethods()) {
            String fieldName = getterField(type, getter);
            if (fieldName == null || result.containsKey(fieldName) || overridesOrOverridden(type, getter)) {
                continue;
            }
            VariableDeclarator variable = instanceField(type, fieldName);
            FieldDeclaration field = (FieldDeclaration) variable.getParentNode().orElseThrow();

            MethodDeclaration setter = null;
            boolean otherSetter = false;
            for (MethodDeclaration candidate : type.getMethods()) {
                if (!candidate.getNameAsString().equals("set" + capitalizedSuffix(getter))
                        || candidate.getParameters().size() != 1 || candidate.isStatic()) {
                    continue;
                }
                if (setter == null && isTrivialSetter(candidate, fieldName, variable)
                        && !field.isFinal() && !overridesOrOverridden(type, candidate)) {
                    setter = candidate;
                } else {
                    otherSetter = true;
                }
            }

            String fieldVisibility = visibility(field);
            String visibility = wider(visibility(getter), fieldVisibility);
            if (setter != null) {
                // Kotlin cannot make a setter more visible than its property.
                visibility = wider(visibility, visibility(setter));
            }
            String setterVisibility;
            if (field.isFinal() || otherSetter) {
                // Final fields are only assigned by constructors. A hand-written setX(...) keeps
                // its method form, so the generated setter must not share its JVM signature.
                setterVisibility = "private";
            } else if (setter != null) {
                setterVisibility = wider(visibility(setter), fieldVisibility);
            } else {
                setterVisibility = fieldVisibility;
            }
            setterVisibility = restrictedSetter(setterVisibility, visibility);
            result.put(fieldName, new Property(fieldName, variable, getter, setter, visibility, setterVisibility));
        }
        return result;
    }

    private static String capitalizedSuffix(MethodDeclaration getter) {
        return getter.getNameAsString().substring(3);
    }

    private static String getterField(TypeDeclaration<?> type, MethodDeclaration method) {
        Matcher matcher = GETTER.matcher(method.getNameAsString());
        if (!matcher.matches() || !method.getParameters().isEmpty() || !isPlainInstanceMethod(method)
                || method.getType().isVoidType()) {
            return null;
        }
        String property = propertyName(matcher.group(1));
        List<Statement> statements = method.getBody().orElseThrow().getStatements();
        if (statements.size() != 1 || !(statements.get(0) instanceof ReturnStmt returnStmt)
                || returnStmt.getExpression().isEmpty()
                || !isFieldReference(returnStmt.getExpression().get(), property)) {
            return null;
        }
        VariableDeclarator variable = instanceField(type, property);
        if (variable == null || !variable.getType().asString().equals(method.getType().asString())) {
            return null;
        }
        return property;
    }

    private static boolean isTrivialSetter(MethodDeclaration method, String fieldName, VariableDeclarator field) {
        if (!isPlainInstanceMethod(method) || !method.getType().isVoidType()) {
            return false;
        }
        Matcher matcher = SETTER.matcher(method.getNameAsString());
        if (!matcher.matches() || !propertyName(matcher.group(1)).equals(fieldName)) {
            return false;
        }
        Parameter parameter = method.getParameter(0);
        if (!parameter.getType().asString().equals(field.getType().asString()) || parameter.isVarArgs()) {
            return false;
        }
        List<Statement> statements = method.getBody().orElseThrow().getStatements();
        if (statements.size() != 1 || !(statements.get(0) instanceof ExpressionStmt expressionStmt)
                || !(expressionStmt.getExpression() instanceof AssignExpr assignment)
                || assignment.getOperator() != AssignExpr.Operator.ASSIGN
                || !(assignment.getValue() instanceof NameExpr value)
                || !value.getNameAsString().equals(parameter.getNameAsString())) {
            return false;
        }
        Expression target = assignment.getTarget();
        if (target instanceof FieldAccessExpr access) {
            return access.getScope().isThisExpr() && access.getNameAsString().equals(fieldName);
        }
        return target instanceof NameExpr name && name.getNameAsString().equals(fieldName)
                && !parameter.getNameAsString().equals(fieldName);
    }

    private static boolean isPlainInstanceMethod(MethodDeclaration method) {
        return !method.isStatic() && !method.isAbstract() && !method.isNative()
                && method.getBody().isPresent() && method.getTypeParameters().isEmpty()
                && method.getAnnotations().isEmpty();
    }

    private static boolean isFieldReference(Expression expression, String field) {
        if (expression instanceof NameExpr name) {
            return name.getNameAsString().equals(field);
        }
        return expression instanceof FieldAccessExpr access && access.getScope().isThisExpr()
                && access.getNameAsString().equals(field);
    }

    private static VariableDeclarator instanceField(TypeDeclaration<?> type, String name) {
        for (BodyDeclaration<?> member : type.getMembers()) {
            if (member instanceof FieldDeclaration field && !field.isStatic()) {
                for (VariableDeclarator variable : field.getVariables()) {
                    if (variable.getNameAsString().equals(name)) {
                        return variable;
                    }
                }
            }
        }
        return null;
    }

    /**
     * True when the method implements or overrides an inherited method, or a
     * subclass in the same file overrides it. Such methods keep their method form
     * because a Kotlin property cannot override a function or vice versa.
     */
    private static boolean overridesOrOverridden(TypeDeclaration<?> type, MethodDeclaration method) {
        String name = method.getNameAsString();
        int arity = method.getParameters().size();
        Optional<com.github.javaparser.ast.CompilationUnit> unit = type.findCompilationUnit();
        if (unit.isPresent()) {
            for (ClassOrInterfaceDeclaration other : unit.get().findAll(ClassOrInterfaceDeclaration.class)) {
                boolean subclass = other.getExtendedTypes().stream()
                        .map(ClassOrInterfaceType::getNameAsString)
                        .anyMatch(type.getNameAsString()::equals);
                if (subclass && other.getMethodsByName(name).stream()
                        .anyMatch(candidate -> candidate.getParameters().size() == arity)) {
                    return true;
                }
            }
        }
        boolean hasSupertypes = type instanceof ClassOrInterfaceDeclaration declaration
                ? !declaration.getExtendedTypes().isEmpty() || !declaration.getImplementedTypes().isEmpty()
                : type instanceof EnumDeclaration enumDeclaration && !enumDeclaration.getImplementedTypes().isEmpty();
        if (!hasSupertypes) {
            return false;
        }
        try {
            ResolvedReferenceTypeDeclaration resolved = type.resolve();
            for (ResolvedReferenceType ancestor : resolved.getAllAncestors()) {
                if (ancestor.getQualifiedName().equals("java.lang.Object")) {
                    continue;
                }
                ResolvedReferenceTypeDeclaration declaration = ancestor.getTypeDeclaration().orElse(null);
                if (declaration == null) {
                    return true;
                }
                for (ResolvedMethodDeclaration inherited : declaration.getDeclaredMethods()) {
                    if (inherited.getName().equals(name) && inherited.getNumberOfParams() == arity) {
                        return true;
                    }
                }
            }
            return false;
        } catch (Throwable unresolved) {
            // Without the supertype we cannot prove the accessor is not an override.
            return true;
        }
    }

    // ---------------------------------------------------------------------
    // Null analysis
    // ---------------------------------------------------------------------

    /**
     * True when a method can return null in Java: it returns the null literal,
     * a conditional with a null branch, {@code Map.get}, or a local that is
     * initialised with one of those or assigned null. {@code Map.get} is only
     * recognised when the symbol solver can resolve the call.
     */
    static boolean returnsNull(MethodDeclaration method) {
        if (method.getBody().isEmpty() || method.getType().isPrimitiveType() || method.getType().isVoidType()) {
            return false;
        }
        for (ReturnStmt returnStmt : directReturns(method.getBody().get())) {
            if (returnStmt.getExpression().isPresent()
                    && mayBeNull(returnStmt.getExpression().get(), method.getBody().get(), 0)) {
                return true;
            }
        }
        return false;
    }

    private static boolean mayBeNull(Expression expression, BlockStmt body, int depth) {
        if (depth > 8) {
            return false;
        }
        if (expression instanceof EnclosedExpr enclosed) {
            return mayBeNull(enclosed.getInner(), body, depth + 1);
        }
        if (expression instanceof NullLiteralExpr) {
            return true;
        }
        if (expression instanceof ConditionalExpr conditional) {
            return mayBeNull(conditional.getThenExpr(), body, depth + 1)
                    || mayBeNull(conditional.getElseExpr(), body, depth + 1);
        }
        if (expression instanceof MethodCallExpr call) {
            return isMapGet(call);
        }
        if (expression instanceof NameExpr name) {
            return isNullableLocal(name.getNameAsString(), body, depth);
        }
        return false;
    }

    /** True for {@code map.get(key)} on a java.util.Map, which returns null for a missing key. */
    static boolean isMapGet(MethodCallExpr call) {
        if (!call.getNameAsString().equals("get") || call.getArguments().size() != 1 || call.getScope().isEmpty()) {
            return false;
        }
        try {
            ResolvedReferenceTypeDeclaration declaring = call.resolve().declaringType();
            return declaring.getQualifiedName().equals("java.util.Map")
                    || declaring.getAllAncestors().stream()
                    .anyMatch(ancestor -> ancestor.getQualifiedName().equals("java.util.Map"));
        } catch (Throwable unresolved) {
            return false;
        }
    }

    private static boolean isNullableLocal(String name, BlockStmt body, int depth) {
        boolean declared = false;
        for (VariableDeclarationExpr declaration : body.findAll(VariableDeclarationExpr.class)) {
            for (VariableDeclarator variable : declaration.getVariables()) {
                if (!variable.getNameAsString().equals(name)) {
                    continue;
                }
                declared = true;
                if (variable.getType().isPrimitiveType()) {
                    return false;
                }
                if (variable.getInitializer().isPresent()
                        && mayBeNull(variable.getInitializer().get(), body, depth + 1)) {
                    return true;
                }
            }
        }
        return declared && isAssignedNull(name, body);
    }

    /** True when the variable is compared with null, or assigned null, in the given body. */
    static boolean isNullChecked(String name, Node body) {
        if (body == null) {
            return false;
        }
        for (BinaryExpr binary : body.findAll(BinaryExpr.class)) {
            if (binary.getOperator() != BinaryExpr.Operator.EQUALS
                    && binary.getOperator() != BinaryExpr.Operator.NOT_EQUALS) {
                continue;
            }
            if ((binary.getLeft() instanceof NullLiteralExpr && isName(binary.getRight(), name))
                    || (binary.getRight() instanceof NullLiteralExpr && isName(binary.getLeft(), name))) {
                return true;
            }
        }
        for (MethodCallExpr call : body.findAll(MethodCallExpr.class)) {
            String method = call.getNameAsString();
            boolean objectsCall = call.getScope().map(scope -> scope.toString().endsWith("Objects")).orElse(false);
            if (objectsCall && (method.equals("isNull") || method.equals("nonNull")
                    || method.equals("requireNonNullElse") || method.equals("requireNonNullElseGet"))
                    && !call.getArguments().isEmpty() && isName(call.getArgument(0), name)) {
                return true;
            }
        }
        return isAssignedNull(name, body);
    }

    private static boolean isAssignedNull(String name, Node body) {
        for (AssignExpr assign : body.findAll(AssignExpr.class)) {
            if (assign.getOperator() == AssignExpr.Operator.ASSIGN
                    && assign.getTarget() instanceof NameExpr target && target.getNameAsString().equals(name)
                    && assign.getValue() instanceof NullLiteralExpr) {
                return true;
            }
        }
        return false;
    }

    private static boolean isName(Expression expression, String name) {
        Expression inner = expression;
        while (inner instanceof EnclosedExpr enclosed) {
            inner = enclosed.getInner();
        }
        return inner instanceof NameExpr nameExpr && nameExpr.getNameAsString().equals(name);
    }

    /** Return statements of a body, ignoring those inside lambdas and nested or anonymous classes. */
    private static List<ReturnStmt> directReturns(Node body) {
        List<ReturnStmt> result = new ArrayList<>();
        collectReturns(body, result);
        return result;
    }

    private static void collectReturns(Node node, List<ReturnStmt> result) {
        for (Node child : node.getChildNodes()) {
            if (child instanceof LambdaExpr || child instanceof LocalClassDeclarationStmt
                    || child instanceof ObjectCreationExpr creation && creation.getAnonymousClassBody().isPresent()) {
                if (child instanceof ObjectCreationExpr creation) {
                    // Constructor arguments still belong to the enclosing method.
                    for (Expression argument : creation.getArguments()) {
                        collectReturns(argument, result);
                    }
                }
                continue;
            }
            if (child instanceof ReturnStmt returnStmt) {
                result.add(returnStmt);
            }
            collectReturns(child, result);
        }
    }

    /** True when control cannot fall through the end of the statement. */
    static boolean cannotCompleteNormally(Statement statement) {
        if (statement instanceof ReturnStmt || statement instanceof ThrowStmt
                || statement instanceof BreakStmt || statement instanceof ContinueStmt) {
            return true;
        }
        if (statement instanceof BlockStmt block) {
            return !block.getStatements().isEmpty()
                    && cannotCompleteNormally(block.getStatements().get(block.getStatements().size() - 1));
        }
        if (statement instanceof IfStmt ifStmt) {
            return ifStmt.getElseStmt().isPresent()
                    && cannotCompleteNormally(ifStmt.getThenStmt())
                    && cannotCompleteNormally(ifStmt.getElseStmt().get());
        }
        return false;
    }

    // ---------------------------------------------------------------------
    // Names and visibility
    // ---------------------------------------------------------------------

    static String propertyName(String suffix) {
        if (suffix.length() > 1 && Character.isUpperCase(suffix.charAt(1))) {
            return suffix;
        }
        return NameUtils.decapitalize(suffix);
    }

    /** Kotlin visibility of a Java declaration: "" for public. */
    static String visibility(Node node) {
        if (node instanceof com.github.javaparser.ast.nodeTypes.NodeWithModifiers<?> withModifiers) {
            if (withModifiers.hasModifier(com.github.javaparser.ast.Modifier.Keyword.PRIVATE)) return "private";
            if (withModifiers.hasModifier(com.github.javaparser.ast.Modifier.Keyword.PROTECTED)) return "protected";
            if (withModifiers.hasModifier(com.github.javaparser.ast.Modifier.Keyword.PUBLIC)) return "";
            Node parent = node.getParentNode().orElse(null);
            if (parent instanceof ClassOrInterfaceDeclaration declaration && declaration.isInterface()
                    && (node instanceof MethodDeclaration || node instanceof FieldDeclaration
                    || node instanceof TypeDeclaration<?>)) {
                return "";
            }
            return "internal";
        }
        return "";
    }

    static int rank(String visibility) {
        return switch (visibility) {
            case "private" -> 0;
            case "protected", "internal" -> 1;
            default -> 2;
        };
    }

    private static String wider(String first, String second) {
        return rank(second) > rank(first) ? second : first;
    }

    /** Setter modifier needed under a property of the given visibility, or null when none is. */
    private static String restrictedSetter(String setter, String property) {
        if (setter.equals(property) || rank(setter) > rank(property)) {
            return null;
        }
        // protected and internal are not comparable in Kotlin; fall back to private.
        return rank(setter) < rank(property) ? setter : "private";
    }
}
