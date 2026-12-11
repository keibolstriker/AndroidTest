# AndroidTest

Aplicación Android para buscar personajes de [The Rick and Morty API](https://rickandmortyapi.com/documentation) y abrir su ficha con imagen, estado, especie y origen.

## Ejecutar

Se necesita JDK 17, Android Studio compatible con AGP 9.1.1, Android SDK 37 y conexión a Internet. Abrir el proyecto y sincronizar Gradle. La URL pública de la API se define junto a Retrofit en `CharacterDataModule.kt`.

```bash
./gradlew :app:assembleDebug
./gradlew clean build
```

El segundo comando compila, ejecuta los tests unitarios y analiza el proyecto con lint.

## Cómo funciona

- `:app` integra la navegación; `:presentation` contiene las pantallas y sus ViewModels; `:domain` define los casos de uso; `:data` consulta la API y gestiona la caché.
- Se busca desde tres caracteres. Cada cambio cancela la búsqueda anterior y espera 300 ms antes de consultar. Se muestra la primera página de resultados.
- La caché en memoria distingue consultas recortadas y caduca a los tres minutos. Los errores de red no se guardan y un HTTP 404 se muestra como lista vacía.

## Tests unitarios (10)

| Módulo | Test | Qué comprueba |
| --- | --- | --- |
| Domain | `blankQueryDoesNotUseRepository` | Una consulta vacía no llega al repositorio. |
| Domain | `shorterThanThreeTrimmedCharactersDoesNotUseRepository` | Menos de tres caracteres útiles no inicia una búsqueda. |
| Domain | `returnsCharacterFromRepository` | El caso de uso pide y devuelve el detalle por ID. |
| Data | `loadsDetailByIdAndMapsOrigin` | El detalle convierte correctamente origen e imagen. |
| Data | `usesCachedResponseBeforeThreeMinutes` | Una consulta repetida antes de tres minutos reutiliza la caché. |
| Data | `refreshesExpiredResponse` | Al cumplirse tres minutos se vuelve a consultar y se actualizan los datos. |
| Data | `keepsQueriesSeparate` | Cada consulta tiene su propia entrada de caché. |
| Data | `doesNotCacheNetworkError` | Un error de red permite volver a intentar la consulta. |
| Data | `treatsNotFoundAsEmptyResults` | Un HTTP 404 se interpreta como ausencia de resultados. |
| Presentation | `cancelsPreviousSearchAndShowsOnlyLatestResults` | La búsqueda anterior se cancela y no sustituye los resultados nuevos. |
