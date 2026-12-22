package fixture;

import java.util.concurrent.Callable;
import net.bytebuddy.asm.Advice;

/**
 * Advice methods in Byte Buddy's shape. Byte Buddy inlines an advice method's code into the method it advises, and
 * maps the advice's parameter slots onto that method's: a write to a parameter (MockK's and Mockito's exit advice set
 * the advised method's return value with {@code returned = callable.call()}) must store to the parameter's own slot.
 * A translator that copies a written parameter into a local of its own at entry stores to the copy, and the stubbed
 * answer is lost (a mocked call returned null). TranslatorCheck checks the slots; run() checks the methods still run
 * as they read.
 */
public class Checks {
  @Advice.OnMethodExit
  static void exit(Object returned, Callable<?> callable) throws Exception {
    if (callable != null) returned = callable.call();
  }

  /** Wide and narrow parameters side by side, each written with a value of its own type and read at the end. */
  @Advice.OnMethodEnter
  static long enter(int count, long total, Object label, double scale) {
    count = count + 1;
    total = total * 2;
    if (label == null) label = "none";
    scale = scale / 2;
    return count + total + (long) scale + label.hashCode();
  }

  /** An instance method: the receiver keeps slot 0. */
  @Advice.OnMethodExit
  Object exitOn(Object returned, Callable<?> callable) throws Exception {
    if (callable != null) returned = callable.call();
    return returned;
  }

  public static String run() throws Exception {
    StringBuilder failures = new StringBuilder();
    exit(null, () -> "stubbed");
    long e = enter(1, 10, null, 9.0);
    if (e != 2 + 20 + 4 + "none".hashCode()) failures.append("enter returned ").append(e).append('\n');
    Object o = new Checks().exitOn("original", () -> "stubbed");
    if (!"stubbed".equals(o)) failures.append("exitOn returned ").append(o).append('\n');
    return failures.toString();
  }
}
