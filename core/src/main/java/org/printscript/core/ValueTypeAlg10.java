package org.printscript.core;

/**
 * The value types of PrintScript 1.0 as an object algebra interface. The type checker passes a type
 * to the core language wherever run-time behavior depends on it (converting the text {@code
 * readInput} returns), and each core algebra decides what a type is for it: for the interpreter, a
 * parser from text to a value.
 */
public interface ValueTypeAlg10<K> {
  K numberType();

  K stringType();
}
