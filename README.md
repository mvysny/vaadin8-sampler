# Vaadin 8 Sampler

Template for a simple Vaadin application that runs from a plain `main()` method on embedded Jetty, via [Vaadin Boot](https://github.com/mvysny/vaadin-boot).
Ideal for testing Vaadin 8 component functionality on the actual framework.

[Live Demo at v-herd.app](https://vaadin8-sampler.v-herd.app/).

This app demoes all the free core components offered by the Vaadin 8 framework,
including the Vaadin 7 compatibility package. Every panel demoes one component and shows
two parts:

* The component itself, demoed as-is
* The pane to the right allows you to control the behavior of the component: it should contain
  controls for all aspects of the component:
  * The behavior of the component, including the caption of the component, tooltip,
    enablement, readonly-ness for fields, etc
  * The themes and styles

You can use the idea of the "Sampler" to demo the custom components of your own app
the same way - you would demo all of your custom layouts, components and fields:
their behavior, colors, styles. The idea is to have a
go-to off-the-shelf recipes and best practices, for new developers to follow.

## Workflow

To compile the entire project, run `./mvnw -C clean package`.

To run the application, you can run the `Main.main()` method from your IDE, then open http://localhost:8080/ .
Alternatively run `./mvnw exec:java` after a build to start the app.

To produce a deployable production mode zip:
- change productionMode to true in the servlet class configuration (nested in the UI class)
- run `./mvnw -C clean package`
- Unzip `target/*.zip` and run the `bin/app` script.

### Docker

To build the app in a container and run it there:

```bash
docker build -t test/vaadin8-sampler:latest .
docker run --rm -ti -p8080:8080 -m256m test/vaadin8-sampler
```

### v-herd.app

[v-herd.app](https://mvysny.github.io/shepherd-traefik/user/) builds the app with the Heroku Java
buildpack and ignores the `Dockerfile`:

- `system.properties` picks JDK 11.
- The buildpack's default `./mvnw clean dependency:list install -DskipTests` compiles the widgetset
  and writes the appassembler launcher, so the repo needs no `.env`.
- `Procfile` starts `target/appassembler/bin/app`. `Main` listens on `$PORT` and falls back to
  8080 when it is not set, so `PORT=8081 ./mvnw exec:java` works locally too.
- Give the project 256 MB. The app needs about 115 MB outside the heap (metaspace alone is about
  40 MB), so `Procfile` caps the heap at 128 MB. The guide's `-Xmx200m` would let the JVM grow past
  256 MB, and the kernel would kill it.

### Client-Side compilation

The generated maven project is using an automatically generated widgetset by default. 
When you add a dependency that needs client-side compilation, the maven plugin will 
automatically generate it for you. Your own client-side customizations can be added into
package "client".

Debugging client side code
  - run `./mvnw vaadin:run-codeserver` on a separate console while the application is running
  - activate Super Dev Mode in the debug window of the application
