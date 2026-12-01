package org.printscript.typechecker;

import org.printscript.core.ValueTypeAlg11;
import org.printscript.source.SourceSpan;
import org.printscript.syntax.TypeAlg11;

/**
 * The checker's type algebra: what a type annotation means for type checking. Each annotation is
 * one of four shared {@link Type} values, so two types are the same exactly when they are the same
 * object.
 */
public final class Types implements TypeAlg11<Type> {
  public static final Type NUMBER =
      new Type("number") {
        @Override
        <K> K in(ValueTypeAlg11<K> alg) {
          return alg.numberType();
        }
      };

  public static final Type STRING =
      new Type("string") {
        @Override
        <K> K in(ValueTypeAlg11<K> alg) {
          return alg.stringType();
        }
      };

  public static final Type BOOLEAN =
      new Type("boolean") {
        @Override
        <K> K in(ValueTypeAlg11<K> alg) {
          return alg.booleanType();
        }
      };

  /** The type of {@code println(…)}: it has no value, so it never reaches the core as a type. */
  public static final Type UNIT =
      new Type("unit") {
        @Override
        <K> K in(ValueTypeAlg11<K> alg) {
          throw new IllegalStateException("unit is never a conversion target");
        }
      };

  @Override
  public Type numberType(SourceSpan span) {
    return NUMBER;
  }

  @Override
  public Type stringType(SourceSpan span) {
    return STRING;
  }

  @Override
  public Type booleanType(SourceSpan span) {
    return BOOLEAN;
  }
}
