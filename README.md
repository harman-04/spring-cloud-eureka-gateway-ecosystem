

#  Spring Cloud: Service Discovery & API Gateway

## Project Overview

In a microservice world, services are dynamic—they start, stop, and change IP addresses constantly. This project solves two major problems:

1. **Where are the services?** (Solved by **Eureka**)
2. **How do I talk to them without 50 different URLs?** (Solved by **API Gateway**)

---

##  Technical Infrastructure

### 1. Eureka Server (The Phonebook)

Located in `eureka-server`, this is the **Registry**.

* Every microservice "calls home" to Eureka to say, "I am alive, and here is my IP."
* `register-with-eureka: false` and `fetch-registry: false` are set in the server's YAML because the phonebook doesn't need to look itself up in its own pages!

### 2. API Gateway (The Front Door)

This is the single entry point for all clients.

* **Dynamic Routing**: Instead of routing to `localhost:8082`, the Gateway uses `lb://DEMO-SERVICE`.
* **Load Balancing**: The `lb://` prefix tells the Gateway to ask Eureka for all instances of `DEMO-SERVICE` and spread the traffic between them.
* **Predicates**: The `- Path=/demo/**` rule ensures that any request starting with `/demo` is automatically forwarded to the correct microservice.

### 3. Demo Microservice (The Worker)

This is a standard service, but by adding the `eureka-client` dependency, it automatically registers itself as `DEMO-SERVICE` when it starts up.

---

##  Component Reference

### `application.yml` (Gateway)

The most important part here is the routing logic. You've successfully integrated **Spring Cloud Gateway WebFlux**, which is non-blocking and much faster than the older Zuul gateway.

### `EurekaServerApplication.java`

The `@EnableEurekaServer` annotation is a "magic" switch that turns a standard Spring Boot app into a powerful discovery engine.

---

##  Execution Order (Crucial!)

To see the magic happen, you must start the services in this exact order:

1. **Start Eureka Server** (Port `8761`).
* *Visit `http://localhost:8761` in your browser to see the dashboard.*


2. **Start Demo Microservice**.
* *Refresh the Eureka dashboard; you should see `DEMO-SERVICE` appear in the list.*


3. **Start API Gateway Service** (Port `8081`).
* *It will register itself and fetch the list of other services.*



###  Testing the Gateway

Instead of calling the Demo Service directly, call it through the Gateway:
**Request**: `GET http://localhost:8081/demo/welcome`

**What happens behind the scenes:**

1. Your request hits the **Gateway** (8081).
2. Gateway sees the path `/demo/welcome`.
3. Gateway asks **Eureka**, "Where is `DEMO-SERVICE`?"
4. Eureka gives the IP/Port.
5. Gateway forwards your request and returns the response: *"Welcome to the demo application..."*

---



### 1. Component Breakdown

You have three microservices:

1. **Eureka Server (`eureka-server`)**: The service registry.
2. **API Gateway (`api-gateway-service`)**: The single entry point for clients, which routes requests.
3. **Demo Service (`demo-microservice`)**: A simple backend service with business logic (a "welcome" message).

Here's a detailed look at each:

#### A. Eureka Server (`eureka-server`)

* **Role:** This is the phone book of your microservices architecture. It's where other services register themselves (IP address, port, service name) so they can be discovered dynamically.
* **Key Annotation:** `@EnableEurekaServer` in the main application class activates the server functionality.
* **Configuration (`application.yml`):**
* Runs on port `8761` (the default for Eureka).
* `register-with-eureka: false` and `fetch-registry: false`: Crucial settings that tell this instance it's the *server*, not a *client*. It shouldn't try to register with itself.



#### B. API Gateway (`api-gateway-service`)

* **Role:** This is the "front door" for all external requests. Instead of clients needing to know the IP and port of every microservice, they only need to know the gateway's address. The gateway handles routing, and could also handle cross-cutting concerns like security, monitoring, and rate limiting.
* **Technology:** It uses **Spring Cloud Gateway with WebFlux** (reactive, non-blocking).
* **Key Dependencies:** `spring-cloud-starter-gateway-server-webflux`, `spring-cloud-starter-netflix-eureka-client`, `spring-cloud-starter-loadbalancer`.
* **Configuration (`application.yml`):**
* Runs on port `8081`.
* It's an Eureka Client, pointing to the server at `http://localhost:8761/eureka/`.
* **Routing Rule:** It has one route configured.
* `id: DEMO-SERVICE`: Just a name for the route.
* `uri: lb://DEMO-SERVICE`: This is the magic part. `lb://` tells the gateway to use Spring Cloud LoadBalancer to resolve the service named `DEMO-SERVICE` from the Eureka registry. It doesn't have a hardcoded IP address.
* `predicates: - Path=/demo/**`: Any request coming to the gateway starting with `/demo/` will be matched to this route.





#### C. Demo Service (`demo-microservice`)

* **Role:** A simple backend service providing a REST endpoint.
* **Key Annotation:** None specific to Eureka is needed in modern versions, having the dependency is enough.
* **Key Dependency:** `spring-cloud-starter-netflix-eureka-client`.
* **Configuration (`application.yml`):**
* `spring.application.name: DEMO-SERVICE`: This is the name under which it will register with Eureka. The gateway uses this exact name in its route URI (`lb://DEMO-SERVICE`).
* It uses a random free port because no `server.port` is defined. This is perfect for a dynamic environment.


* **Controller:** Exposes a single GET endpoint at `/demo/welcome` that returns a simple string.

---

### 2. Architectural Diagrams

#### High-Level Architecture

This diagram shows how an external client's request flows through the system.

```mermaid
graph TD
    %% Node Definitions
    Client[External Client<br/>e.g., Browser/Postman]
    
    subgraph Infrastructure ["Infrastructure"]
        Eureka[Eureka Server Registry<br/>Port: 8761]
    end

    subgraph Edge ["Edge Server"]
        Gateway[API Gateway Service<br/>Port: 8081]
    end

    subgraph Business ["Business Microservices"]
        DemoService[DEMO-SERVICE<br/>Random Port]
    end

    %% Flow Logic
    Client --> Gateway

    %% Gateway Routing
    Gateway -- "Route: /demo/**" --> DemoService

    %% Service Registration & Discovery
    Gateway -.-> |Discover 'DEMO-SERVICE'| Eureka
    DemoService -.-> |Register as 'DEMO-SERVICE'| Eureka

    %% Style Definitions (Optimized for Light & Dark Mode)
    %% Uses accessible color palettes that maintain contrast
    style Gateway fill:#7b1fa2,stroke:#ce93d8,stroke-width:2px,color:#fff
    style Eureka fill:#f57f17,stroke:#fff176,stroke-width:2px,color:#fff
    style DemoService fill:#1565c0,stroke:#90caf9,stroke-width:2px,color:#fff
    style Client fill:#37474f,stroke:#cfd8dc,stroke-width:2px,color:#fff
    
    %% Subgraph Styling
    style Infrastructure fill:none,stroke:#666,stroke-dasharray: 5 5
    style Edge fill:none,stroke:#666,stroke-dasharray: 5 5
    style Business fill:none,stroke:#666,stroke-dasharray: 5 5
```

#### Sequence Diagram: Request Flow

This diagram illustrates the step-by-step process of a request for `/demo/welcome`.

```mermaid
sequenceDiagram
    autonumber
    
    %% Participant Definitions with color-neutral accessibility
    actor Client
    
    box "Edge Server (Purple)" #4a148c
    participant Gateway as Gateway (8081)
    participant LB as LoadBalancer
    end
    
    box "Registry (Amber)" #ff6f00
    participant Eureka as Eureka (8761)
    end
    
    box "Services (Blue)" #0d47a1
    participant DemoService as DEMO-SERVICE
    end

    %% Startup/Registration Phase
    Note over Gateway, DemoService: Registration Phase
    DemoService->>Eureka: Register (IP/Port)
    Gateway->>Eureka: Fetch & Cache Registry
    
    %% Request Execution Phase
    Note over Client, DemoService: Execution Phase
    Client->>Gateway: Request: /demo/welcome
    activate Gateway

    Note right of Gateway: 1. Predicate Match<br/>Path matched to DEMO-SERVICE

    Note right of Gateway: 2. Instance Resolution
    Gateway->>LB: Get Instance (lb://DEMO-SERVICE)
    activate LB
    LB-->>Gateway: Return Instance URL
    deactivate LB

    Note right of Gateway: 3. Forwarding
    Gateway->>DemoService: Forward Request
    activate DemoService
    DemoService-->>Gateway: 200 OK Response
    deactivate DemoService

    Note right of Gateway: 4. Final Delivery
    Gateway-->>Client: Return Data
    deactivate Gateway
```

### How to Run and Test It

1. **Start Eureka Server:** Run `EurekaServerApplication`. Access `http://localhost:8761` in your browser to see the dashboard.
2. **Start Demo Service:** Run `DemoMicroserviceApplication`. Refresh the Eureka dashboard; you should see `DEMO-SERVICE` listed in the "Instances currently registered with Eureka" section. Note its random port.
3. **Start API Gateway:** Run `ApiGatewayServiceApplication`. It will start on port `8081`.
4. **Test:** Open your browser or Postman and go to `http://localhost:8081/demo/welcome`.
* The request hits the Gateway on port `8081`.
* The Gateway recognizes the `/demo/` path.
* It asks Eureka where `DEMO-SERVICE` is.
* It forwards the request to the Demo Service's actual IP and port.
* You get the response: `"Welcome to the demo application call through gateway with eureka server"`.