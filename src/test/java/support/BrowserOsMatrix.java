package support;

import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

public final class BrowserOsMatrix {
  private BrowserOsMatrix() {}

  public static Stream<Arguments> browserOsCombinations() {
    return Stream.of(
        Arguments.of("Chrome", "128.0", "Windows 10"),
        Arguments.of("MicrosoftEdge", "127.0", "macOS Ventura"),
        Arguments.of("Firefox", "130.0", "Windows 11"),
        Arguments.of("Internet Explorer", "11.0", "Windows 10"));
  }
}
