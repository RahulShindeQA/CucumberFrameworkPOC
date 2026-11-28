# Cucumber Framework POC

A public-safe Java automation example inspired by reusable patterns in an existing automation codebase. The sample tests run against a small HTML shopping page included here, so no external application account is needed.

## Skills shown

| Skill | Example in this POC | What it shows |
|---|---|---|
| Maven | `pom.xml` | Dependency management, compilation, and test execution |
| Java | Framework helpers, hooks, page object, and step definitions | Reusable object-oriented automation code |
| Cucumber and Gherkin | `src/test/resources/features/` | Tags, parameterized steps, Scenario Outline + Examples, and DataTables |
| Selenium WebDriver | `DriverManager`, `WaitActions`, `FormActions`, page objects | Browser control, explicit waits, typing, dropdown selection, scrolling, clicks, and child windows |
| Java Streams | `src/test/java/com/rahulshinde/automation/steps/DemoSteps.java` | Convert DataTables, filter/sort values, collect a map, join output, reduce totals |
| TestNG | `CucumberTestRunner`, `testng.xml` | Running Cucumber scenarios through TestNG |
| Page Object Model | `StorePage` | Keeping selectors and page actions out of step definitions |
| Hooks and dependency injection | `ScenarioHooks`, `TestContext` | Per-scenario setup/cleanup and failure screenshots |
| ExtentReports | Cucumber adapter and `extent.properties` | HTML report with scenario results and attached screenshots |
| Local and BrowserStack runs | `DriverManager`, `BrowserStackTunnel`, `src/test/resources/browserstackConfig/local.conf.json` | Local browsers or remote sessions with a tunnel and a safe sample capability profile |
| Excel | `ExcelDataUtils`, `data/products.xlsx` scenario | Read workbook data to drive browser actions, and write workbook cells |
| Test data, email, and JDBC | `TestDataFactory`, `ConfigReader`, `MailboxActions`, `DatabaseActions` | Dummy data, configuration, IMAPS read, guarded deletion, parameterized SQL |
| Log4j2 | `ScenarioHooks`, `log4j2.xml` | Scenario lifecycle logging |
| Docker | `Dockerfile`, `compose.yaml` | Repeatable headless Chrome runs in a container, locally or in CI |
| Jenkins and GitHub Actions | `Jenkinsfile`, `.github/workflows/ci.yml` | CI/CD triggers on pushes, pull requests, and successful GitHub deployments; report artifacts |

## Framework architecture

```mermaid
flowchart LR
    LOCALRUN["Local terminal<br/>Maven or Docker Compose"] --> MVN["Maven profile"]
    JENKINS["Jenkins<br/>GitHub push webhook<br/>Maven or Docker"] --> MVN
    GHA["GitHub Actions<br/>push / pull request / deployment success"] --> MVN
    MVN --> SUITE["TestNG suite XML"]
    FEATURES["Gherkin feature files"] --> RUNNER["CucumberTestRunner<br/>TestNG DataProvider"]
    SUITE --> RUNNER

    RUNNER --> HOOKS["ScenarioHooks<br/>@ui setup and cleanup"]
    RUNNER --> STEPS["Step definitions"]
    STEPS --> CONTEXT["TestContext<br/>scenario-scoped objects"]
    CONTEXT --> PAGES["Page objects<br/>DemoPage / StorePage"]
    PAGES --> COMMON["Shared helpers<br/>waits, browser, form, Excel"]

    CONFIG["ConfigReader<br/>test-data.properties"] --> HOOKS
    CONFIG --> DRIVER["DriverManager"]
    HOOKS --> SERVER["DemoSiteServer"]
    SERVER --> HTML["demo.html / store.html"]
    HOOKS --> DRIVER
    DRIVER --> LOCAL["Browser on test host<br/>developer PC or CI agent"]
    DRIVER --> REMOTE["BrowserStack browser"]
    HOOKS --> TUNNEL["BrowserStackTunnel<br/>remote mode"]
    SERVER -. "demo page through tunnel" .-> TUNNEL
    TUNNEL -.-> REMOTE

    STEPS --> STREAMS["Java Streams scenario<br/>no browser hook"]
    STEPS --> XLSX["ExcelDataUtils"]
    XLSX --> WORKBOOK["products.xlsx"]

    RUNNER --> REPORTS["Cucumber + Extent reports"]
    HOOKS --> EVIDENCE["Failure screenshots + Log4j2"]
    COMMON -. "optional helpers" .-> OPTIONAL["MailboxActions / DatabaseActions"]
```

Run with Maven or Docker Compose from a local terminal, or let Jenkins run the job. In local mode, the browser opens on the machine executing the tests, such as your computer or a Jenkins agent; the Docker run uses headless Chromium inside the container. In BrowserStack mode, the test process starts the local tunnel and serves the demo page to a remote browser. GitHub Actions runs the same Docker-based Maven suite on every push and pull request, and after a successful GitHub deployment event. UI scenarios pass from Gherkin through step definitions and page objects to the shared helpers. The Java Streams scenario runs without starting a browser. Mailbox and database helpers are available for examples but aren’t invoked by the included scenarios.

## Reusable helper methods

The `common` source tree contains the generic helpers inspired by the shared code:

- Browser lifecycle: start, get, and quit a thread-local browser; local Chrome, Firefox, Edge, or remote BrowserStack.
- Browser actions: navigate, refresh, get title/current URL, open a tab, switch tabs, close the current tab.
- Waits and interaction: visibility/clickability waits by locator or element, click, clear, JavaScript click/clear, scrolling to an element, and form text/dropdown helpers.
- Child windows: wait for and switch to a child window, then close it and return to the parent.
- Assertions and conversions: compare strings and numbers, check text containment, add values, and convert between strings and numeric types.
- Output and evidence: create folders, timestamp run folders, and capture/save screenshots.
- Test data/configuration: generate reserved-domain emails and IDs, read properties, and read/write spreadsheet cells/columns.
- Mailbox operations: find the newest email with an exact subject, preview exact-subject deletion, and delete only with an explicit opt-in.
- Database operations: run parameterized JDBC queries, fetch one value, and execute updates using environment-only connection settings.

OTP parsing and application-specific popup behavior are not included because they depend on external systems or site-specific selectors. BrowserStack, mailbox, and database credentials are read from environment variables only; `.env.example` contains placeholders. Add a JDBC driver for the database you choose before using `DatabaseActions`.

## Sample test files

- Feature: `src/test/resources/features/store.feature`
- Step definitions: `src/test/java/com/rahulshinde/automation/steps/StoreSteps.java`
- Page object: `src/test/java/com/rahulshinde/automation/pages/StorePage.java`
- Form feature and outline: `src/test/resources/features/form_demo.feature`
- Child-window feature: `src/test/resources/features/child_window.feature`
- Java Stream feature: `src/test/resources/features/stream_processing.feature`
- New demo page: `src/test/resources/demo/demo.html` (served at `/demo.html`)
- Shared form actions: `common/src/main/java/com/rahulshinde/automation/common/FormActions.java`
- Remote-browser profiles: `src/test/resources/browserstackConfig/single.conf.json`, `parallel.conf.json`, and `local.conf.json`
- Sample settings: `src/test/resources/config/test-data.properties`
- Hooks and browser lifecycle: `src/test/java/com/rahulshinde/automation/hooks/ScenarioHooks.java`
- Shared configuration: `common/src/main/java/com/rahulshinde/automation/common/ConfigReader.java`
- TestNG suite files: `src/test/resources/testng.xml` and six named suites under `src/test/resources/TestNGSuites/Browserstack/` and `src/test/resources/TestNGSuites/Local/`
- Extent adapter configuration: `src/test/resources/extent.properties`
- Log4j2 configuration: `src/test/resources/log4j2.xml`
- Local demo HTML: `src/test/resources/demo/store.html`

## Run it

Requirements for a local Maven run: Java 17+, Maven, and Chrome. Firefox and Edge are also supported by Selenium Manager. The Docker image currently includes headless Chromium.

The Cucumber TestNG adapter is pinned to the current 7.x line to preserve the TestNG runner style from the reference code. Cucumber 8 deprecates that adapter, so moving to Cucumber 8 later would also mean changing the runner. ExtentReports is included because it is part of the requested stack; its upstream project says it is being sunset.

```powershell
mvn clean test
```

To run the suite in a container instead, install Docker Desktop or Docker Engine with Compose and run:

```powershell
docker compose run --build --rm tests clean test
```

The image contains headless Chromium and its driver. Set `HEADLESS=false` in the shell environment only if the container has a display server; normal container runs should remain headless. Reports are written under the project `target/` directory on the host.

This uses `TestNGSuites/Local/single.local.testng.xml`. Jenkins lets you select any of the six suite files and checks that its browser mode matches the selected run mode.

Choose a browser with `-DBROWSER=firefox` or `-DBROWSER=edge`. Headless mode is enabled by default; use `-DHEADLESS=false` to show it. Run only tagged scenarios with:

```powershell
mvn test "-Dcucumber.filter.tags=@smoke"
```

Selenium Manager resolves a matching driver automatically. The first browser run can need network access to retrieve that driver.

Reports and screenshots:

- Cucumber HTML/JSON: `target/cucumber-reports/`
- Extent HTML: `target/extent/ExtentReport.html`
- Failure screenshots: `target/screenshots/`
- Log4j2 output: `target/logs/automation.log` and console, configured by `src/test/resources/log4j2.xml`

The failure hook attaches a PNG to the Cucumber scenario; the Extent adapter includes that attachment in its report.

### BrowserStack

Set `BROWSERSTACK_USERNAME` and `BROWSERSTACK_ACCESS_KEY` in the environment, then run:

```powershell
mvn clean test -Pbrowserstack
```

For a container run in PowerShell, set those same environment variables and `RUN_MODE=browserstack`, then run:

```powershell
$env:RUN_MODE = "browserstack"
$env:BROWSERSTACK_USERNAME = "your_username"
$env:BROWSERSTACK_ACCESS_KEY = "your_access_key"
docker compose run --build --rm tests clean test -Pbrowserstack
```

Use your own account values in the shell; don’t commit them to the repository.

Choose a different suite by overriding the Maven property, for example:

```powershell
mvn clean test "-Dtestng.suite=src/test/resources/TestNGSuites/Local/parallel.local.testng.xml"
mvn clean test -Pbrowserstack "-Dtestng.suite=src/test/resources/TestNGSuites/Browserstack/parallel.browserstack.testng.xml"
```

The test page is served from this machine. The run starts a BrowserStack Local tunnel so the remote browser can reach it. The sample values in `.env.example` are placeholders and cannot authenticate.

### Jenkins

The `Jenkinsfile` has `RUN_MODE` choices for `local` or `browserstack`, and `EXECUTION_ENV` choices for Maven on the agent or Docker. Configure Jenkins tools named `Java 17` and `Maven`; Docker runs also need Docker Engine and Compose on the agent. For remote runs, add a Jenkins username/password credential with ID `browserstack`; the pipeline binds the two fields as environment variables and archives Cucumber, Extent, and screenshot outputs. The `githubPush()` trigger starts the Jenkins job after pushes when the Jenkins GitHub plugin and repository webhook are configured. This sample does not deploy an application. To trigger checks after a real deployment in Jenkins, connect the deploy job to this test job or add a post-deployment stage.

GitHub Actions already starts the checks automatically on pushes and pull requests. It also listens for a successful GitHub deployment event, so a connected deployment workflow can trigger the suite after deployment. The sample scenarios still use the bundled demo page; configure the deployed application URL and selectors to make them actual application smoke checks. In the GitHub Actions page, open the workflow run to see results and download its report artifacts. A normal push runs CI before deployment; the deployment event covers the post-deployment trigger.

### Mailbox helpers

Set `MAIL_HOST`, `MAIL_USERNAME`, and `MAIL_PASSWORD` as environment variables to use IMAPS. `MailboxActions.readLatestWithExactSubject("Demo verification")` returns the newest matching message. First preview cleanup with `deleteWithExactSubject(subject, true)`. Real deletion requires `deleteWithExactSubject(subject, false)` and `MAIL_DELETE_ENABLED=true`. No mailbox operation is called by the sample scenarios.

### Excel helper examples

The `store.feature` workbook scenario reads the `Products` sheet and adds its rows through the page object. `ExcelDataUtils.readCell(path, "Users", 1, 0)` reads a formatted cell, `readColumn(path, "Users", 0)` returns a column, and `writeCell(path, "Users", 1, 0, "Demo")` updates a cell in an existing workbook.

### Cucumber and Java Stream examples

`form_demo.feature` uses a Scenario Outline with Examples plus a DataTable. Its step definition converts the table rows into a `Map` with `stream()` and `collect()`, then calls page-object methods that use shared helpers to clear/type text, select a dropdown option, and click submit. `child_window.feature` scrolls to a button, clicks it, waits for the child browser window, checks its heading, closes it, and switches back to the parent. `stream_processing.feature` is a non-UI scenario: it reads score rows from a DataTable, filters and sorts a stream, joins the values, and totals them with `reduce()`.

The properties file documents environment URL selection, timeout values, data/report paths, remote-browser settings, and mail configuration. `ConfigReader.selectedEnvironmentUrl()` resolves `APP_ENV` to the chosen URL key; it returns blank until a sample URL is configured. The UI samples still run against the bundled demo fixture. The JSON profile shows a remote capability profile; the executable remote session currently reads credentials and selected capabilities from properties/environment variables in `DriverManager`.

## Skills observed in the reference codebase

The inspected folders contain 15 Gherkin feature files, 17 step-definition Java files, 26 page-object Java files, 21 shared-library Java classes, and 6 TestNG suite XML files. Source-file counts show Selenium imports in 54 files, Cucumber Java imports in 16, TestNG imports in 7, Apache POI in 6, ExtentReports in 5, and Log4j in 42. These are file counts, not individual calls.

Those skills are used for browser automation, behavior scenarios, suite selection, waits, test data, Excel workbooks, logging, screenshots, reports, remote browser runs, and mailbox tasks. The POC demonstrates the transferable framework skills with a local fixture and dummy configuration.

## Sensitive values replaced with dummy values

- Real application environment addresses are replaced by the bundled local demo page and its local tunnel URL.
- Login values are non-working examples: `demo.user` and `not-a-real-password`.
- BrowserStack account values are placeholders: `your_username` and `your_access_key`; code reads the real values only from environment variables.
- Mail host/account/password values are placeholders: `imap.example.invalid`, `demo@example.invalid`, and `not-a-real-password`.
- Database URL/account/password values are placeholders: `db.example.invalid`, `demo_user`, and `not-a-real-password`.
- Generated email values use `example.invalid`, a reserved example domain.

No real environment URL, account credential, or mailbox detail from the source projects is included in this POC.
