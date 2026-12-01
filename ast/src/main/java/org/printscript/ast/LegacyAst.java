package org.printscript.ast;

import java.util.List;
import java.util.Optional;
import org.printscript.ast.nodes.expressions.BinaryExpressionSyntax;
import org.printscript.ast.nodes.expressions.BinaryOperator;
import org.printscript.ast.nodes.expressions.CallExpressionSyntax;
import org.printscript.ast.nodes.expressions.ExpressionSyntax;
import org.printscript.ast.nodes.expressions.IdentifierExpressionSyntax;
import org.printscript.ast.nodes.expressions.LiteralExpressionSyntax;
import org.printscript.ast.nodes.statements.AssignmentSyntax;
import org.printscript.ast.nodes.statements.BlockStatementSyntax;
import org.printscript.ast.nodes.statements.ExpressionStatementSyntax;
import org.printscript.ast.nodes.statements.IfStatementSyntax;
import org.printscript.ast.nodes.statements.StatementSyntax;
import org.printscript.ast.nodes.statements.VariableDeclarationSyntax;
import org.printscript.source.SourceSpan;
import org.printscript.syntax.Name;
import org.printscript.syntax.StmtAlg11;
import org.printscript.types.TypeName;

/**
 * Transitional statement algebra that builds the old tree, like the paper's {@code IntFactory} (§3,
 * Fig. 3), so the not-yet-migrated checker, interpreter and analyzer keep running behind the new
 * parser.
 */
public final class LegacyAst implements StmtAlg11<String, ExpressionSyntax, StatementSyntax> {
  @Override
  public String numberType(SourceSpan span) {
    return "number";
  }

  @Override
  public String stringType(SourceSpan span) {
    return "string";
  }

  @Override
  public String booleanType(SourceSpan span) {
    return "boolean";
  }

  @Override
  public ExpressionSyntax numberLiteral(String digits, SourceSpan span) {
    return new LiteralExpressionSyntax(digits, TypeName.NUMBER, span);
  }

  @Override
  public ExpressionSyntax stringLiteral(String value, SourceSpan span) {
    return new LiteralExpressionSyntax(value, TypeName.STRING, span);
  }

  @Override
  public ExpressionSyntax booleanLiteral(boolean value, SourceSpan span) {
    return new LiteralExpressionSyntax(String.valueOf(value), TypeName.BOOLEAN, span);
  }

  @Override
  public ExpressionSyntax identifier(String name, SourceSpan span) {
    return new IdentifierExpressionSyntax(name, span);
  }

  @Override
  public ExpressionSyntax add(ExpressionSyntax left, ExpressionSyntax right, SourceSpan span) {
    return new BinaryExpressionSyntax(left, BinaryOperator.ADD, right);
  }

  @Override
  public ExpressionSyntax subtract(ExpressionSyntax left, ExpressionSyntax right, SourceSpan span) {
    return new BinaryExpressionSyntax(left, BinaryOperator.SUBTRACT, right);
  }

  @Override
  public ExpressionSyntax multiply(ExpressionSyntax left, ExpressionSyntax right, SourceSpan span) {
    return new BinaryExpressionSyntax(left, BinaryOperator.MULTIPLY, right);
  }

  @Override
  public ExpressionSyntax divide(ExpressionSyntax left, ExpressionSyntax right, SourceSpan span) {
    return new BinaryExpressionSyntax(left, BinaryOperator.DIVIDE, right);
  }

  @Override
  public ExpressionSyntax call(String callee, List<ExpressionSyntax> arguments, SourceSpan span) {
    return new CallExpressionSyntax(callee, arguments, span);
  }

  @Override
  public StatementSyntax letDeclaration(
      Name name, String type, Optional<ExpressionSyntax> initializer, SourceSpan span) {
    return new VariableDeclarationSyntax(false, name.value(), name.span(), type, initializer, span);
  }

  @Override
  public StatementSyntax constDeclaration(
      Name name, String type, Optional<ExpressionSyntax> initializer, SourceSpan span) {
    return new VariableDeclarationSyntax(true, name.value(), name.span(), type, initializer, span);
  }

  @Override
  public StatementSyntax assignment(Name name, ExpressionSyntax value, SourceSpan span) {
    return new AssignmentSyntax(name.value(), value, span);
  }

  @Override
  public StatementSyntax expressionStatement(ExpressionSyntax expression, SourceSpan span) {
    return new ExpressionStatementSyntax(expression, span);
  }

  @Override
  public StatementSyntax ifElse(
      ExpressionSyntax condition,
      List<StatementSyntax> thenBranch,
      Optional<List<StatementSyntax>> elseBranch,
      SourceSpan span) {
    return new IfStatementSyntax(
        condition,
        new BlockStatementSyntax(thenBranch, span),
        elseBranch.map(statements -> new BlockStatementSyntax(statements, span)),
        span);
  }
}
