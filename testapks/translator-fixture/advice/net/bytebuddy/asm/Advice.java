package net.bytebuddy.asm;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Byte Buddy's advice annotations, by name only: the translator keeps an advice method's parameters in place. */
public final class Advice {
  private Advice() {}

  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.METHOD)
  public @interface OnMethodEnter {}

  @Retention(RetentionPolicy.RUNTIME)
  @Target(ElementType.METHOD)
  public @interface OnMethodExit {}
}
