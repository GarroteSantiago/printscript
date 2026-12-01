package org.printscript.analyzer;

import java.util.regex.Pattern;

/**
 * A naming style as the analyzer stores it in its config: the rule a name must match and the label
 * diagnostics use. Built only by {@link NamingStyles}.
 */
public final class NamingStyle {
  private final String label;
  private final Pattern pattern;

  NamingStyle(String label, String regex) {
    this.label = label;
    this.pattern = Pattern.compile(regex);
  }

  public boolean matches(String name) {
    return pattern.matcher(name).matches();
  }

  @Override
  public String toString() {
    return label;
  }
}
