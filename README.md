# Challenge: Centro de control de misiones

Proyecto base en Java 21 para el challenge de Desarrollo de Software II. Lean [CHALLENGE.md](CHALLENGE.md) antes de comenzar.

El proyecto contiene `Mision`, una consola `CentroControl`, `EvaluadorMision`, un cliente HTTP `GaleriaNasa` y dos pruebas iniciales. La regla de capacidad **está pendiente**: al intentar evaluar una misión, el programa informa que deben implementarla. No hay Dockerfile ni workflow; son parte del reto. Observabilidad es opcional.

## Preparación

Se necesita Java 21 y, para la primera descarga de Gradle y dependencias, acceso a internet. Desde la raíz:

```bash
chmod +x gradlew
./gradlew clean test
./gradlew classes
java -cp build/classes/java/main CentroControl --galeria
java -cp build/classes/java/main CentroControl Aurora 1000 400 600
```

En Windows usen `gradlew.bat` en lugar de `./gradlew` y no necesitan `chmod`. La galería consulta la API pública de imágenes NASA y devuelve JSON; necesita conexión. La ejecución de Aurora inicialmente indica que la regla está pendiente. La galería es informativa y no determina si la misión puede despegar. Las pruebas existentes no prueban todavía la regla de capacidad.

## ¿Qué aporta la API de la NASA y cómo la consultamos?

Una API es una forma de solicitar datos a otro servicio. En este proyecto, `GaleriaNasa` consulta la **NASA Image and Video Library** para obtener información sobre imágenes relacionadas con Apollo. La API no evalúa si la carga cabe en la nave: es una consulta informativa, separada de la regla de negocio.

La dirección utilizada es:

```text
https://images-api.nasa.gov/search?q=apollo&media_type=image&page_size=3
```

- `search` identifica la búsqueda.
- `q=apollo` indica el texto que queremos buscar.
- `media_type=image` solicita resultados de imágenes.
- `page_size=3` pide hasta tres resultados por página.

El método HTTP es **GET** porque estamos solicitando información. La API responde con JSON, un texto que representa los datos con objetos y listas. Su estructura puede contener, por ejemplo:

```json
{
  "collection": {
    "items": [
      {
        "data": [
          {
            "nasa_id": "identificador-del-recurso",
            "title": "Título del recurso",
            "description": "Descripción del recurso"
          }
        ],
        "links": [
          { "href": "https://...", "rel": "preview" }
        ]
      }
    ]
  }
}
```

Este fragmento es **ilustrativo**: los valores reales cambian y no todos los resultados incluyen los mismos campos. `collection.items` agrupa los resultados; `data` puede incluir el identificador, el título y la descripción; `links` puede incluir una dirección de vista previa. Una URL de imagen es un enlace al recurso: el contenido de la imagen se obtiene aparte.

### ¿Qué hace el proyecto con la respuesta?

1. `CentroControl` reconoce el argumento `--galeria` y llama a `GaleriaNasa`.
2. `GaleriaNasa` construye la solicitud GET con `HttpClient` y establece tiempos de espera.
3. Si recibe HTTP **200**, devuelve el cuerpo de la respuesta como un `String`.
4. `CentroControl` muestra ese JSON completo en la consola. **La base todavía no extrae por separado el título, el identificador ni las imágenes.**
5. Si ocurre un problema de conexión o la respuesta HTTP no es 200, el programa informa que no pudo consultar la galería.

Para comprobar la consulta real, desde la raíz y después de compilar:

```bash
./gradlew classes
java -cp build/classes/java/main CentroControl --galeria
```

En Windows reemplacen `./gradlew` por `gradlew.bat`. Comparen la salida con la dirección abierta en el navegador. La respuesta y las imágenes pueden cambiar; no se espera un título fijo. Necesitan internet y que la API esté disponible. Si no responde, registren el error observado y no lo presenten como un resultado exitoso.

### ¿Qué comprueba la prueba automatizada?

`GaleriaNasaTest` inicia un **servidor local simulado** que devuelve un JSON conocido y comprueba que el cliente recibe ese cuerpo. La prueba no necesita consultar la NASA y no demuestra que el servicio real esté disponible. La consulta de consola anterior permite comprobar la integración real por separado.

Documentación: [NASA Image and Video Library API](https://images.nasa.gov/docs/images.nasa.gov_api_docs.pdf) y [Java HttpClient](https://docs.oracle.com/en/java/javase/21/docs/api/java.net.http/java/net/http/HttpClient.html).

## ¿Quieren ejecutar la imagen de un compañero en otro computador?

**Exploración opcional:** una imagen Docker es un paquete construido con la aplicación y lo necesario para ejecutarla; un contenedor es una instancia que se crea y ejecuta a partir de esa imagen. Para este challenge, primero deben implementar la regla, crear el Dockerfile y construir la imagen. Estas instrucciones suponen que ambos computadores tienen Docker instalado y en ejecución, y que la imagen se construyó como `centro-misiones:1.0`. Compartir la imagen no es un requisito obligatorio del reto.

### Opción A: compartir un archivo, sin publicar en un registro

**En el computador de quien construyó la imagen**, desde cualquier carpeta donde quiera guardar el archivo:

```bash
docker image ls
docker save -o centro-misiones.tar centro-misiones:1.0
```

`docker save` guarda la imagen y su etiqueta en el archivo `centro-misiones.tar`. Compartan ese archivo con su compañero usando el medio que acuerden. Puede ser grande: verifiquen su tamaño antes de enviarlo.

**En el computador que recibe el archivo**, ubiquen la terminal en la carpeta donde lo guardaron y ejecuten:

```bash
docker load -i centro-misiones.tar
docker image ls
docker run --rm centro-misiones:1.0 Aurora 1000 400 600
```

`docker load` incorpora la imagen al Docker de ese computador; `docker image ls` permite confirmar el nombre y la etiqueta. `docker run` crea y ejecuta un contenedor a partir de esa imagen. Si implementaron la regla y el `ENTRYPOINT` como se pide, el ejemplo debe mostrar que la misión fue aprobada. `--rm` elimina el contenedor al terminar, pero conserva la imagen.

### Opción B: compartir mediante Docker Hub

Un registro como Docker Hub permite publicar una imagen para que otra persona la descargue. El nombre indica dónde buscarla. En estos ejemplos, **reemplacen `tuusuario` por la cuenta real** y creen o seleccionen un repositorio de imágenes al que puedan publicar. Confirmen que la persona receptora tenga permiso si el repositorio es privado.

**Quien publica**, después de construir `centro-misiones:1.0`:

```bash
docker login
docker tag centro-misiones:1.0 tuusuario/centro-misiones:1.0
docker push tuusuario/centro-misiones:1.0
```

`docker tag` añade un nombre que incluye la cuenta, el repositorio y la etiqueta `1.0`; `docker push` publica esa imagen en el registro. `docker login` solicita autenticación de forma interactiva: no escriban contraseñas ni tokens en el código o en el repositorio. Informen al compañero el **nombre y etiqueta exactos** que publicaron.

**Quien recibe** sustituye el nombre por el que le compartieron y ejecuta:

```bash
docker pull tuusuario/centro-misiones:1.0
docker image ls
docker run --rm tuusuario/centro-misiones:1.0 Aurora 1000 400 600
```

`docker pull` descarga la imagen identificada por ese nombre y etiqueta. Si es privada, el receptor necesitará permisos e iniciar sesión. Como alternativa, pueden compartir el código y el Dockerfile para que su compañero construya su propia imagen con `docker build`; en ese caso comparte el proyecto y la receta de construcción.

La imagen conserva lo que se incluyó al construirla, pero no garantiza por sí sola que todos los servicios externos estén disponibles. Por ejemplo, consultar la galería de NASA seguirá requiriendo conexión y que la API responda. Anoten el comando y los argumentos usados para que otra persona pueda repetir la comprobación.



---

# Evidencias y cierre de la entrega

## Datos de entrega

- Repositorio / Pull Request: https://github.com/yilmar1212/desarrollo-software-ii-reto-github-actions.git
- Commit: 695074c78d40fb318f88fe18481be909d42306e2 (se obtiene con `git log -1 --format=%H`)
- Rama: `grupo#5/valentina-yilmar`
- Imagen Docker (Drive): https://drive.google.com/drive/folders/1_IdXGKnDXS7BbwMpE-uZ5NPFXPuZWKr8?usp=drive_link

## Ficha de evidencias

| Caso | Entrada | Esperado | Observado | Evidencia |
|---|---|---|---|---|
| Misión aprobada | `Aurora 1000 400 600` | `APROBADA` | `APROBADA` | Captura de consola |
| Misión rechazada | `Aurora 1000 400 601` | `RECHAZADA` | `RECHAZADA: capacidad superada` | Captura de consola |
| Dato inválido | `Aurora 1000 -1` | Mensaje de datos inválidos | `Datos inválidos: Los pesos no pueden ser negativos: -1` | Captura de consola |
| Pruebas locales | `.\gradlew.bat clean test` | Todas en verde | 10 tests, 0 fallos, 100 % | Captura de `build/reports/tests/test/index.html` |
| GitHub Actions | Pull Request en el fork | Job `test` en verde y artefacto | `Success` (44 s), job `test` en verde (41 s), artefacto `reporte-pruebas` (8,19 KB) | Captura de la pestaña Actions |
| Docker, aprobada | `docker run --rm centro-misiones:1.0 Aurora 1000 400 600` | `APROBADA` | `APROBADA` | Captura de terminal |
| Docker, rechazada | `docker run --rm centro-misiones:1.0 Aurora 1000 400 601` | `RECHAZADA` | `RECHAZADA: capacidad superada` | Captura de terminal |
| Galería NASA (consulta real) | `CentroControl --galeria` | JSON con resultados | Respuesta JSON con 3 resultados de 5940 coincidencias (`total_hits`), entre ellos "Apollo Footprint" (PIA24439) y "APOLLO X - CREW" (s69-35505) | Captura de terminal |
| Galería NASA (prueba simulada) | `GaleriaNasaTest` | Verde | Verde (1 de las 10 pruebas) | Reporte de pruebas |

La consulta real y la prueba simulada son evidencias distintas: la primera comprueba la integración con la NASA y la segunda solo que el cliente interpreta bien una respuesta conocida.

## Preguntas del reto

**¿Qué representa una imagen Docker?** Un paquete construido con la aplicación y todo lo necesario para ejecutarla (Java y las clases compiladas). Es una plantilla que no se ejecuta por sí sola.

**¿Qué es un contenedor?** Una instancia en ejecución creada a partir de una imagen. Con `docker run` se crea, ejecuta la aplicación y, con `--rm`, se elimina al terminar; la imagen se conserva.

**¿Por qué hay que reconstruir la imagen al cambiar el código?** Porque la imagen guarda las clases compiladas en el momento del `docker build`. Un contenedor nuevo parte de esa imagen y no ve los cambios posteriores; hay que volver a ejecutar `docker build`.

**¿Por qué el `ENTRYPOINT` no incluye los argumentos?** Fija solo el programa (`java -cp /app/classes CentroControl`); los argumentos (`Aurora 1000 400 600`) se pasan en `docker run`, así la misma imagen sirve para cualquier misión.

**¿Por qué dos etapas en el Dockerfile?** La primera (JDK 21) compila y ejecuta las pruebas; la segunda (JRE 21) solo ejecuta las clases compiladas. La imagen final queda más pequeña y sin herramientas de compilación.

**¿Qué hace `GaleriaNasa`?** Envía una solicitud HTTP `GET` con `HttpClient` a `https://images-api.nasa.gov/search?q=apollo&media_type=image&page_size=3`, con tiempos de espera de . Si recibe código 200, devuelve el cuerpo JSON; si hay un error de conexión o el código no es 200, el programa informa que no pudo consultar la galería.

**¿Por qué la prueba usa un servidor local?** Para que la prueba sea rápida, repetible y no dependa de internet ni de que la API de NASA esté disponible. Solo demuestra que el cliente procesa bien una respuesta conocida, no que el servicio real funcione.

**¿Qué pasa si la API no responde?** La consulta termina por tiempo de espera o por un código distinto de 200, el programa informa que no pudo consultar la galería y no se presenta como éxito. La regla de capacidad no se ve afectada porque la galería es informativa.

## Qué funciona y siguiente paso

Funcionan la regla de capacidad, las 10 pruebas, el CI en GitHub Actions, la ejecución en Docker y la consulta real a la API de NASA. 

## Distribución para la presentación

- Yilmar: 202459662
- Valentina: 202459411

Sugerencia de reparto: regla y pruebas / Actions y Docker / API de NASA y entrega.