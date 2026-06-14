# Miniapp - Recipe Manager

Esta es una aplicación backend diseñada para importar recetas desde un archivo local, consultar sus detalles en una API externa (TheMealDB) y almacenar toda la información estructurada en una base de datos relacional.

## 🛠 Stack Tecnológico

*   **Java 21**: Lenguaje principal de desarrollo.
*   **Spring Boot**: Framework base para la construcción rápida de la aplicación.
*   **Spring Data JPA**: Abstracción sobre Hibernate para el mapeo objeto-relacional y la creación de repositorios.
*   **H2 Database**: Base de datos en memoria utilizada para un almacenamiento rápido y pruebas.
    *   **Acceso vía web**: Abre tu navegador en `http://localhost:8080/h2-console`.
    *   **JDBC URL**: `jdbc:h2:mem:testdb`.
    *   **Usuario**: `sa`.
    *   **Contraseña**: *(déjalo en blanco)*.
*   **Spring Web (RestClient)**: Para realizar las peticiones HTTP a la API pública de TheMealDB.
*   **Jackson**: Utilizado para serializar y deserializar (mapear) las respuestas JSON de la API hacia objetos Java (DTOs).
*   **Maven**: Gestor de dependencias y ciclo de vida de construcción.

## 📂 Estructura de Archivos

El proyecto sigue una arquitectura clásica multicapa (Layered Architecture):

```
src/main/java/com/prueba/miniapp/
 ├── client/
 │    └── MealDbClient.java             # Lógica de conexión a TheMealDB API
 ├── dto/
 │    ├── MealDTO.java                  # Representación de los datos JSON de la API
 │    └── MealResponseDTO.java          # Wrapper para la lista de recetas del JSON
 ├── model/
 │    ├── Recipe.java                   # Entidad principal de la Receta
 │    ├── Ingredient.java               # Entidad de Ingrediente
 │    ├── RecipeIngredient.java         # Entidad intermedia (Tabla de unión con cantidad)
 │    └── RecipeIngredientId.java       # Clave primaria compuesta para la tabla intermedia
 ├── repository/
 │    ├── RecipeRepository.java         # Operaciones JPA para Recipe
 │    └── IngredientRepository.java     # Operaciones JPA para Ingredient
 ├── runner/
 │    └── RecipeDataImporter.java       # Script de inicio (CommandLineRunner) que lee el fichero y delega el proceso
 ├── service/
 │    ├── RecipeFileReaderService.java  # Servicio para leer el fichero de texto local
 │    └── RecipeProcessingService.java  # Servicio principal con la lógica de negocio (consulta a API y guardado en BD)
 └── MiniappApplication.java            # Punto de entrada de Spring Boot

src/main/resources/
 ├── application.properties             # Configuración de H2 y Spring
 └── recipes.txt                        # Lista inicial de recetas a buscar
```

## 🗄️ Modelo de Datos

La base de datos sigue un modelo fuertemente tipado y normalizado para evitar duplicidad y permitir búsquedas eficientes. Está compuesto por 3 tablas principales:

1.  **`Recipe` (Receta)**:
    *   Almacena la información intrínseca de la receta: `id`, `name` (único) e `instructions`.
2.  **`Ingredient` (Ingrediente)**:
    *   Almacena un listado único de ingredientes: `id`, `name` (único). Si varias recetas usan "Sal", solo hay un registro de "Sal".
3.  **`RecipeIngredient` (Tabla intermedia / Tabla de Unión)**:
    *   Relaciona de forma N:M (Muchos a Muchos) las recetas y los ingredientes.
    *   **Clave primaria compuesta**: Utiliza `@IdClass(RecipeIngredientId.class)` formada por `recipe_id` e `ingredient_id`.
    *   **Columna extra**: Incluye la propiedad `measure`, permitiendo guardar la medida o cantidad exacta de un ingrediente específico para una receta concreta.
    *   **Optimización para LLM**: Esta normalización elimina los 20 campos redundantes y nulos de la API original, creando una estructura densa y sin ruido para ser procesada eficientemente por modelos de recomendación basados en IA.

## 💡 Sobre la Extracción de Datos de la API

He decidido limitar los datos extraídos de TheMealDB basándome estrictamente en el caso de uso del enunciado: el objetivo del sistema es **cruzar los productos del carrito del cliente con los ingredientes de las recetas** para generar recomendaciones. Cualquier información ajena a la relación Receta-Ingrediente no aporta valor funcional a este objetivo y, por el contrario, introduciría "ruido". Por este motivo he decidido omitir campos como enlaces a YouTube, miniaturas, etiquetas, categorías o región de origen.

## 🚀 Futuras Mejoras

Si la aplicación escala en el futuro, se podrían incorporar las siguientes funcionalidades:

*   **API REST Propia (Controllers)**: Exponer endpoints (`@RestController`) para permitir consultar, crear, modificar o borrar recetas guardadas directamente en nuestra base de datos desde un frontal web o móvil.
*   **Migración de Base de Datos**: Sustituir H2 por una base de datos persistente y robusta para entornos de producción (como PostgreSQL o MySQL).
*   **Testing**: Añadir capas de tests unitarios (con JUnit y Mockito) para los servicios, y tests de integración (usando `@DataJpaTest`) para asegurar la persistencia correcta en base de datos.
*   **Ejecución Asíncrona o Planificada**: Mover la importación de datos (`RecipeDataImporter`) a una tarea `@Scheduled` (cron job) para actualizar la base de datos periódicamente sin bloquear el arranque de la app.

## 🤖 Uso de Inteligencia Artificial

Para la resolución de esta prueba, he utilizado Inteligencia Artificial (Gemini). Mi objetivo ha sido utilizar la IA para validar mis decisiones de diseño, contrastar enfoques de modelado de datos y acelerar la escritura, manteniendo siempre el control sobre la lógica de negocio.

A continuación, detallo el flujo de trabajo y la división de responsabilidades:

### Flujo de Trabajo y Prompts de Validación

El desarrollo se planteó de forma iterativa, utilizando la IA para someter a escrutinio mis propuestas antes de implementarlas:

1.  **Validación del Stack y Arquetipo**:
    *   **Consulta planteada**: "Tengo pensado abordar este proyecto usando Spring Boot con H2 para agilizar el desarrollo y facilitar la prueba local. Aun así, dadas las características de este ejercicio, ¿qué otras arquitecturas dentro del ecosistema Java moderno se adaptarían bien para evitar descartar opciones más ligeras por inercia?"
    *   **Resultado**: La IA me proporcionó una comparativa con otras opciones (como Java Vanilla con SQLite o scripts puros en Java 21). Evaluar este abanico me permitió confirmar con total seguridad que mi elección inicial de Spring Boot seguía siendo la más sólida, robusta y escalable, garantizando que era una decisión meditada y no solo la opción "por defecto".

2.  **Modelado de Base de Datos y JPA (Claves Compuestas)**:
    *   **Consulta planteada**: "Para la base de datos, tengo claro que necesito una tabla intermedia N:M explícita para almacenar la cantidad/medida del ingrediente. Con este diseño en mente, ¿qué pros y contras técnicos ves en usar esta tabla de unión?"
    *   **Resultado**: La IA analizó mi propuesta y confirmó que el uso de `@EmbeddedId` (o `@IdClass`) representaba con mayor fidelidad este modelo relacional. Una vez respaldada mi decisión de diseño, delegué en la IA la generación mecánica de la sintaxis (*boilerplate*) para las anotaciones JPA y la clase `Serializable` de la clave compuesta.

3.  **Optimización de Dependencias**:
    *   **Consulta planteada**: "¿Qué dependencias crees necesarias para poder llevar a cabo la idea de arquitectura que quiero en Spring Boot?"
    *   **Resultado**: La IA analizó mi propuesta y confirmó las dependencias que eran necesarias para llevar a cabo mi idea.

### División de Responsabilidades: Desarrollador vs. IA

**Mis Decisiones (Lógica y Arquitectura)**:
*   Elección del stack tecnológico (Java 21, Spring Boot, Maven) y diseño de la estructura de paquetes.
*   Diseño lógico de la base de datos: Imposición de la tabla intermedia `RecipeIngredient` para guardar las cantidades y cumplir el requisito futuro del cruce con el "carrito de la compra".
*   Decisión de limpiar y transformar los datos brutos de TheMealDB para optimizarlos de cara a su ingesta por modelos de lenguaje (LLMs).

**Delegación a la IA (Sintaxis y Herramientas)**:
*   Generación de la sintaxis específica para las anotaciones complejas de Spring Data JPA.
*   Plantilla inicial para la configuración del nuevo `RestClient` de Spring.
