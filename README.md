# Smart Campus REST API

## API Overview
The three main resources are:

- `Room`
- `Sensor`
- `SensorReading`

## Build and Run

### Requirements
- Java 8 or above
- Tomcat 9

### Run in NetBeans
1. Download and extract the Tomcat package.
2. Open the project in NetBeans.
3. Go to `Services -> Servers`.
4. If Tomcat is not already listed, add it and point NetBeans to the Tomcat folder.
5. Under `Services -> Servers -> Apache Tomcat or TomEE`, right click the server and press `Start`.
6. In the `Projects` tab, open `Smart Campus API`.
7. Right click the project and press `Run`.
8. Open the API at:

```text
http://localhost:8080/smart-campus-api/api/v1
```

## Sample curl Commands

Get the discovery endpoint and see the main API information.

```bash
curl http://localhost:8080/smart-campus-api/api/v1
```

Get the full list of rooms.

```bash
curl http://localhost:8080/smart-campus-api/api/v1/rooms
```

Create a new room.

```bash
curl -i -X POST http://localhost:8080/smart-campus-api/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"CAV-201","name":"Cavendish Lab","capacity":35}'
```

Create a new sensor in an existing room.

```bash
curl -i -X POST http://localhost:8080/smart-campus-api/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"TEMP-010","type":"Temperature","status":"ACTIVE","currentValue":20.0,"roomId":"LIB-301"}'
```

Get only sensors of type `CO2`.

```bash
curl http://localhost:8080/smart-campus-api/api/v1/sensors?type=CO2
```

Add a new reading to sensor `TEMP-001`.

```bash
curl -i -X POST http://localhost:8080/smart-campus-api/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":22.7}'
```

## Answers to the Coursework Questions

### Part 1

#### 1.1 Default lifecycle of a JAX-RS resource class
In JAX-RS, resource classes are usually request-scoped by default, so a new instance is created for each request. So they are not normally singletons. Because of that, instance variables in the resource class are not a safe place to keep shared state for the whole application. In this project, the shared state is stored in central in-memory collections instead. Since multiple requests could access that data at the same time, using thread-safe structures like `ConcurrentHashMap` and synchronized lists helps avoid race conditions and data getting messed up.

#### 1.2 Why hypermedia is useful
Hypermedia is useful because the server can include links in the response that show the client what it can do next. This means the client does not have to hardcode every action beforehand and can just follow the links returned by the API. That makes the API more self-descriptive and less dependent on fixed documentation. It also reduces tight coupling, because the client is guided by the server response instead of relying completely on predefined routes.

### Part 2

#### 2.1 Returning only ids or full room objects
If the API returns only room ids, the response is smaller and lighter, which is useful if the client only needs the identifiers. The downside is that the client might then need to make extra requests to get the full room details. Returning full room objects is more convenient because the client gets all the information straight away, but the response is larger and might include data that is not actually needed. So really, it comes down to a trade-off between efficiency and convenience.

#### 2.2 Is DELETE idempotent here
Yes, DELETE is idempotent here. If a room is deleted once, sending the same DELETE request again will not change the server state any further. The second request might return `404 Not Found` because the room is already gone, but nothing new happens on the server after the first delete. So even if the response code changes, the operation is still idempotent.

### Part 3

#### 3.1 What happens if the client sends the wrong content type
`@Consumes(MediaType.APPLICATION_JSON)` means that method is expecting a JSON request body. So if the client sends something like `text/plain` or `application/xml`, JAX-RS will not find a suitable match for that content type. In most cases, the request would be rejected with `415 Unsupported Media Type`. This helps enforce the API contract and stops the endpoint from trying to process data in a format it does not support.

#### 3.2 Why a query parameter is better for filtering
A query parameter is better for filtering because the client is still requesting the same collection, just with a condition added. For example, `/sensors?type=CO2` is still the sensors collection, only filtered by type. That is what query parameters are commonly used for, such as filtering, sorting, or searching. Path parameters are usually better for identifying one specific resource. So using the path for filtering can make it look like a different resource instead of just a filtered version of the same collection.

### Part 4

#### 4.1 Benefit of the sub-resource locator
The sub-resource locator is useful because it keeps the code cleaner and more organised. Instead of putting everything into one large resource class, it lets related logic be split properly. In this case, `SensorResource` handles general sensor operations, while `SensorReadingResource` handles the readings for a specific sensor. This makes the code easier to read, easier to maintain, and less cluttered overall.

#### 4.2 Historical reading management
Each sensor can store multiple historical readings in the in-memory datastore. `GET /sensors/{sensorId}/readings` returns the reading history for that sensor, while `POST /sensors/{sensorId}/readings` adds a new reading for that same sensor. When a new reading is added, the parent sensor’s `currentValue` is also updated. This keeps the main sensor resource consistent with the latest recorded value.

### Part 5

#### 5.1 Why 409 Conflict is used when deleting a non-empty room
`409 Conflict` is suitable here because the request itself is valid, but it cannot be completed because of the current state of the resource. In this case, the room still has sensors assigned to it, so deleting it would break the system rules and leave invalid relationships behind. So the issue is not the request format, but the fact that the room is not in a state where it can be deleted.

#### 5.2 Why 422 is better than 404 for an invalid roomId inside sensor creation
`422 Unprocessable Entity` is more accurate here because the JSON body itself is valid, but one of the values inside it is not. The `roomId` refers to a room that does not exist, so the problem is with the data sent in the request body. `404 Not Found` would be less precise because the endpoint does exist. The issue is the invalid reference inside the payload, not the URL.

#### 5.3 Why 403 is used for a maintenance sensor
`403 Forbidden` is used because the server understands the request, but refuses to allow it. In this project, a sensor in `MAINTENANCE` is not allowed to accept new readings. So the request is understood properly, but the action is blocked because of the sensor’s current state.

#### 5.4 Why stack traces should not be exposed
Stack traces should not be exposed because they can reveal internal details about the system. For example, they may show class names, method names, package names, file paths, or framework details. That kind of information can help someone understand how the application is built and potentially look for weaknesses. Returning a generic `500 Internal Server Error` is safer because it avoids exposing those internal details.

#### 5.5 Why filters are better for logging
Filters are better for logging because logging is something that applies across the whole API, not just one method. Using a JAX-RS filter means it can be handled in one central place instead of repeating `Logger.info()` in every resource method. This keeps the code cleaner, avoids duplication, and makes logging more consistent across all requests and responses.
