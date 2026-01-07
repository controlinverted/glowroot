# Glowroot Project Overview

## What is Glowroot?

Glowroot is a production-ready, open-source Application Performance Monitoring (APM) solution for Java applications. It provides automatic tracing and metrics collection for JVM-based applications with minimal configuration required.

## Key Features

- **Automatic instrumentation** for many popular Java frameworks and libraries
- **Live tracing and profiling** with configurable sampling
- **Metrics aggregation and rollup** for historical analysis
- **Distributed tracing** across multiple services
- **Alerting system** with threshold, heartbeat, and synthetic monitors
- **Agent configuration management** from central UI
- **Low overhead** with efficient bytecode weaving
- **Embedded and Central deployment modes**

## System Requirements

- **Agent**: Java 8+
- **Central Collector**: Java 17+
- **Build**: Java 11+ and Maven 3.8.0+

## Architecture Overview

Glowroot consists of two main deployment modes:

### 1. Embedded Mode
- Agent + embedded collector + UI all in one JVM
- Uses H2 database for local storage
- Accessible via http://localhost:4000
- Perfect for development and smaller deployments

### 2. Central Collector Mode
- Lightweight agents send data to a central collector
- Central collector uses Apache Cassandra for storage
- Scalable architecture for production deployments
- Multiple agents report to one central instance

## Project Structure

The project is organized as a multi-module Maven project:

```
glowroot/
├── agent/                      # Agent implementation
│   ├── api/                    # Public agent API
│   ├── plugin-api/             # Plugin development API
│   ├── bytecode-api/           # Bytecode manipulation API
│   ├── core/                   # Core agent implementation
│   ├── embedded/               # Embedded collector mode
│   ├── it-harness/             # Integration test framework
│   ├── shaded/                 # Shaded distributions
│   │   ├── embedded/           # Shaded embedded agent
│   │   ├── core/               # Shaded agent core
│   │   ├── central-https-*/    # Platform-specific gRPC clients
│   │   └── logging-logstash/   # Logstash integration
│   ├── plugins/                # Framework-specific plugins (27 plugins)
│   │   ├── servlet-plugin/     # Servlet instrumentation
│   │   ├── jdbc-plugin/        # JDBC instrumentation
│   │   ├── spring-plugin/      # Spring framework
│   │   ├── hibernate-plugin/   # Hibernate ORM
│   │   ├── kafka-plugin/       # Apache Kafka
│   │   ├── redis-plugin/       # Redis
│   │   ├── mongodb-plugin/     # MongoDB
│   │   └── ...                 # 20+ more plugins
│   ├── integration-tests/      # Agent integration tests
│   ├── benchmarks/             # JMH performance benchmarks
│   ├── ui-sandbox/             # UI development sandbox
│   ├── dist-maven-plugin/      # Distribution build plugin
│   └── dist/                   # Binary distribution assembly
│
├── central/                    # Central collector implementation
│   ├── src/main/java/          # Central collector services
│   │   └── org/glowroot/central/
│   │       ├── CentralModule.java          # Main module
│   │       ├── GrpcServer.java             # gRPC ingestion
│   │       ├── CollectorServiceImpl.java   # Data collection
│   │       ├── RollupService.java          # Data aggregation
│   │       ├── CentralAlertingService.java # Alert management
│   │       ├── SyntheticMonitorService.java# Synthetic monitoring
│   │       └── repo/                       # Cassandra repositories
│   ├── src/main/conf/          # Configuration templates
│   ├── src/main/rpm/           # RPM packaging
│   ├── Dockerfile              # Docker image definition
│   └── docker-entrypoint.sh    # Docker startup script
│
├── ui/                         # Web UI implementation
│   ├── app/                    # AngularJS application
│   │   ├── scripts/            # JavaScript controllers/services
│   │   ├── views/              # HTML templates
│   │   ├── styles/             # LESS/CSS stylesheets
│   │   └── index.html          # Main entry point
│   ├── src/                    # Java backend
│   │   └── main/java/          # Netty HTTP server
│   ├── Gruntfile.js            # Build configuration
│   ├── bower.json              # Frontend dependencies
│   └── package.json            # Node.js build tools
│
├── wire-api/                   # Protocol Buffers definitions
│   └── src/main/protobuf/      # gRPC service contracts
│
├── common/                     # Shared utilities (agent side)
│   └── src/main/java/          # Config models, utilities
│
├── common2/                    # Shared utilities (server side)
│   └── src/main/java/          # Repository interfaces, models
│
├── build/                      # Build utilities
│   ├── license-bundle/         # License information
│   └── multi-lib-tests/        # Multi-version library testing
│
└── webdriver-tests/            # Browser-based integration tests
    └── src/test/java/          # Selenium WebDriver tests
```

## Technology Stack

### Agent
- **Java**: Core language (Java 8+ compatible)
- **ASM**: Bytecode manipulation library
- **Guava**: Utility library (shaded)
- **Immutables**: Code generation for value objects
- **gRPC + Protobuf**: Communication with central collector
- **Netty**: HTTP client for gRPC (shaded)
- **H2**: Embedded database (embedded mode only)
- **SLF4J + Logback**: Logging framework

### Central Collector
- **Java 17+**: Required for central services
- **Apache Cassandra**: Distributed database for storage
- **DataStax Cassandra Driver**: Database client
- **gRPC + Protobuf**: Agent communication protocol
- **Netty**: HTTP server for UI
- **Guice**: Dependency injection

### Web UI
- **AngularJS 1.7**: Frontend framework
- **Bootstrap 4**: UI component library
- **jQuery**: DOM manipulation
- **D3.js**: Data visualization
- **Flot**: Charting library
- **CodeMirror**: Code editor
- **Moment.js**: Date/time handling
- **Handlebars**: Template engine

### Build Tools
- **Maven**: Build automation and dependency management
- **Node.js + NPM**: JavaScript build tools
- **Grunt**: Task runner for frontend assets
- **Bower**: Frontend package manager
- **frontend-maven-plugin**: Integrates Node/Grunt into Maven

### Testing & Quality
- **JUnit**: Unit testing
- **Selenium WebDriver**: Browser testing
- **JMH**: Microbenchmarking
- **SonarQube**: Code quality analysis
- **Checker Framework**: Null safety verification
- **Sauce Labs**: Cross-browser testing (CI)

## Core Components

### Agent Core
- **MainEntryPoint**: Java agent initialization
- **AgentPremain**: JVM agent premain entry point
- **TransactionRegistry**: Active transaction tracking
- **ThreadContextImpl**: Thread-local transaction context
- **BytecodeServiceImpl**: Bytecode weaving service
- **WeavingClassFileTransformer**: Bytecode transformation
- **PluginServiceImpl**: Plugin lifecycle management

### Instrumentation Plugins
Glowroot includes 27+ framework-specific plugins:
- **Web frameworks**: Servlet, Jakarta Servlet, JAX-RS, JAX-WS, Spring MVC, Struts, JSF, Play, Grails
- **Databases**: JDBC, Hibernate, Cassandra, MongoDB, Redis, Elasticsearch
- **Messaging**: JMS, Kafka, Apache Camel
- **Async/Scheduling**: Executor, Quartz
- **Networking**: HTTP Client, Netty, Java HTTP Server
- **Logging**: Logger plugin for log integration
- **Other**: EJB, JSP, Mail

### Central Collector Services
- **CollectorServiceImpl**: Receives trace and metric data from agents
- **DownstreamServiceImpl**: Sends configuration and live requests to agents
- **GrpcServer**: gRPC endpoint for agent communication
- **RollupService**: Aggregates data at multiple time intervals
- **CentralAlertingService**: Evaluates alert conditions and sends notifications
- **SyntheticMonitorService**: Executes synthetic monitors and health checks
- **HeartbeatAlertingService**: Monitors agent connectivity

### Data Storage
- **Embedded Mode**: H2 embedded database
- **Central Mode**: Apache Cassandra cluster
- **Repositories**: Abstract data access layer
  - AgentRepository
  - TransactionRepository
  - AggregateRepository
  - TraceRepository
  - ConfigRepository
  - AlertRepository
  - SyntheticResultRepository

### Web UI
- **Backend**: Netty-based HTTP server serving REST API and static assets
- **Frontend**: Single-page AngularJS application
- **Features**:
  - Real-time transaction traces
  - Interactive flame graphs
  - Time-series metric charts
  - Query analysis and profiling
  - Configuration management
  - Alert configuration
  - Agent health monitoring

## Build Process

### Standard Build
```bash
mvn clean install
```
Binary distribution is created in `agent/dist/target/`.

### UI Development
```bash
# Start UI sandbox with sample data
# Run org.glowroot.agent.ui.sandbox.UiSandboxMain

# Serve UI with live reload (proxies to localhost:4000)
cd ui
./grunt serve

# Serve UI against demo site
./grunt serve:demo
```

### Integration Tests
Integration tests run during Maven's `integration-test` phase:
- Agent tests use custom weaving classloader or spawned JVM
- Browser tests use Selenium WebDriver (Firefox default)
- CI runs against multiple browsers via Sauce Labs

### Benchmarks
```bash
cd agent/benchmarks
mvn clean package
java -jar target/benchmarks.jar -jvmArgs -javaagent:path/to/glowroot.jar
```

## Key Design Principles

### Dependency Shading
All third-party libraries used by the agent are shaded under `org.glowroot.agent.shaded` package to prevent version conflicts with monitored applications.

### Bytecode Weaving
- Uses ASM for low-level bytecode manipulation
- Minimal overhead with optimized weaving
- Supports multiple weaving strategies (timer, trace entry, transaction)
- Plugin-based extensibility

### Code Generation
- **Immutables**: Generates immutable value objects, builders, and equals/hashCode
- Reduces boilerplate and ensures consistency
- Requires m2e-apt plugin for Eclipse users

### Null Safety
- Uses Checker Framework's Nullness Checker
- Enforced in CI builds
- Eliminates null pointer exceptions through static analysis

### Performance Focus
- Low overhead instrumentation
- Efficient data structures (e.g., NestedTimerMap)
- Configurable sampling and thresholds
- Async processing where possible
- JMH benchmarks for critical paths

## Deployment Options

### Quick Start (Embedded Mode)
1. Download and unzip glowroot-0.14.4-dist.zip
2. Add `-javaagent:path/to/glowroot.jar` to JVM args
3. Start application
4. Access UI at http://localhost:4000

### Central Collector Deployment
1. Set up Apache Cassandra cluster
2. Deploy glowroot-central (Docker, RPM, or manual)
3. Configure central collector connection in agent
4. Deploy agents to monitored applications

### Docker Deployment
```bash
docker run -d -p 4000:4000 -p 8181:8181 \
  -v /path/to/glowroot-central-data:/data \
  glowroot/glowroot-central
```

## Configuration

### Agent Configuration
- **Embedded mode**: `glowroot/config.json` and `glowroot/admin.json`
- **Central mode**: Managed from central UI
- **System properties**: Can override certain settings
- **Environment variables**: Support for containerized deployments

### Central Collector Configuration
- **glowroot-central.properties**: Main configuration
- **Cassandra connection**: Host, port, credentials
- **gRPC settings**: Port, SSL, authentication
- **SMTP settings**: Email alerts
- **Web settings**: HTTP port, session timeout

## Monitoring Capabilities

### Trace Collection
- Automatic transaction detection
- Distributed trace correlation
- Custom spans via API
- Error capture with stack traces
- SQL query capture and profiling

### Metrics
- Transaction throughput and response times
- Error rates and counts
- CPU and heap memory usage
- Thread counts and deadlock detection
- Database query statistics
- External service calls

### Alerting
- **Threshold alerts**: Trigger on metric conditions
- **Heartbeat alerts**: Agent connectivity monitoring
- **Synthetic monitors**: Proactive health checks
- **Notification channels**: Email, webhooks

## Extensibility

### Plugin Development
1. Implement plugin interface using plugin-api
2. Define pointcuts for method interception
3. Add instrumentation logic
4. Package as separate module
5. Deploy with agent (automatically loaded)

### Custom Instrumentation
- Use public API for manual instrumentation
- Add custom metrics and attributes
- Create custom spans and timers
- Integrate with custom frameworks

## License

- **Source Code**: Apache License 2.0
- **Third-Party Software**: See [Third Party Software wiki](https://github.com/glowroot/glowroot/wiki/Third-Party-Software)

## Resources

- **GitHub**: https://github.com/glowroot/glowroot
- **Documentation**: https://github.com/glowroot/glowroot/wiki
- **Issue Tracker**: https://github.com/glowroot/glowroot/issues
- **Google Group**: https://groups.google.com/forum/#!forum/glowroot
- **Twitter**: [@glowroot](https://twitter.com/glowroot)
- **Demo**: https://demo.glowroot.org
- **SonarQube**: https://sonarcloud.io/dashboard?id=org.glowroot%3Aglowroot-parent

## Development Workflow

### IDE Setup
- Import as Maven project
- Install m2e-apt plugin (Eclipse) for annotation processing
- Enable "Automatically configure JDT APT" in Maven settings
- Run `mvn clean install` to generate sources

### Making Changes
1. Create feature branch
2. Make changes following existing patterns
3. Run tests: `mvn clean install`
4. Run UI sandbox for UI changes
5. Submit pull request

### Code Quality
- SonarQube analysis on all commits
- Checker Framework null safety checks in CI
- WebDriver tests on multiple browsers (Sauce Labs)
- Integration tests with real frameworks

## Version Information

- **Current Version**: 0.14.4
- **Release**: Stable production release
- **gRPC**: 1.72.0
- **Protobuf**: 3.25.3
- **Netty**: 4.1.110.Final
- **AngularJS**: 1.7.9
