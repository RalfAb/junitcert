# junitcert

A minimal Java 17 Maven project configured for JUnit 5 (JUnit Jupiter).

## Run tests

From the project root, run:

```sh
mvn test
```

Maven discovers JUnit Jupiter tests under `src/test/java`. Put application
code under `src/main/java` and tests under `src/test/java`, following the same
package structure in both trees. Add tests using `@Test` from
`org.junit.jupiter.api.Test` and assertions from
`org.junit.jupiter.api.Assertions`.

## Browser scenarios

The UI scenarios are JUnit 5 parameterized tests driven by Selenium WebDriver
on TestMu AI's remote grid. Each scenario runs on Chrome 128.0 on Windows 10,
Microsoft Edge 127.0 on macOS Ventura, Firefox 130.0 on Windows 11, and
Internet Explorer 11.0 on Windows 10. Set `LT_USERNAME` and
`LT_ACCESS_KEY` before running `mvn test`; optionally set `LT_HUB_URL` to use a
different Selenium endpoint.

On Windows, set those variables in PowerShell and run `.\run-tests.ps1`. If
Maven is not on `PATH`, pass its executable path with
`.\run-tests.ps1 -MavenExecutable 'C:\path\to\mvn.cmd'`.

The shared browser setup and playground URL are in
`src/test/java/support/SeleniumPlaygroundTest.java`. Each remote session
enables network capture, video, step screenshots, and browser console logs.
Tests have a 20-second JUnit timeout. Scenario 1 checks the Female radio-button
result message. Remote browser startup and page readiness happen in JUnit
setup, outside the 20-second test-method timeout. Scenario 2 checks that
“Follow On Twitter” opens a distinct window handle, then closes all browser
windows with `WebDriver.quit()`.

**Note:** The current TestMu Playground's radio-result and popup handlers are
not IE 11 compatible, so those two IE cases fail. This is a limitation of the
hosted page; the tests should not fake these behaviors to hide it.

## Generate Playwright tests

Playwright is retained for code generation; the browser scenario tests use
Selenium. Run Playwright codegen with:

```sh
mvn exec:java -e -Dexec.mainClass=com.microsoft.playwright.CLI "-Dexec.args=codegen --target java-junit https://example.com"
```

Codegen opens a browser and inspector. To save generated code to a file, add
`-o <path>` to the `exec.args` value.
