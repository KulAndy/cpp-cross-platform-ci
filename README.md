# C++ Cross-Platform CI/CD

Projekt szkoleniowy pokazujący budowanie i testowanie aplikacji C++20 na różnych toolchainach oraz wykorzystanie CMake, Ninja i Jenkins.

Repozytorium: <https://github.com/KulAndy/cpp-cross-platform-ci>

## Spis treści

- [Co zawiera projekt](#co-zawiera-projekt)
- [Wymagania](#wymagania)
- [Pobranie repozytorium](#pobranie-repozytorium)
- [Szybki start](#szybki-start)
- [Konfiguracje CMake](#konfiguracje-cmake)
- [Najważniejsze komendy](#najważniejsze-komendy)
- [Uruchamianie programu i testów](#uruchamianie-programu-i-testów)
- [Czyszczenie](#czyszczenie)
- [Jenkins i Docker](#jenkins-i-docker)
- [Rozwiązywanie problemów](#rozwiązywanie-problemów)

## Co zawiera projekt

- C++20
- bibliotekę `tinycore`
- aplikację CLI `tinycalc`
- testy jednostkowe GoogleTest
- CMake 3.25+ i Ninja
- konfiguracje GCC Debug, Clang Debug i GCC Release
- kontrolę ostrzeżeń kompilatora (`-Wall -Wextra -Wpedantic -Werror`, a dla MSVC `/W4 /WX`)
- konfiguracje narzędzi `clang-format`, `clang-tidy` i `cppcheck`

## Wymagania

Na systemie Linux (przykładowo Ubuntu/Debian):

```bash
sudo apt update
sudo apt install -y \
  git cmake ninja-build build-essential clang \
  clang-format clang-tidy cppcheck
```

Wymagane jest CMake 3.25 lub nowsze. Testy pobierają GoogleTest 1.15.2 przez CMake FetchContent podczas pierwszej konfiguracji, dlatego pierwsze budowanie wymaga dostępu do Internetu.

Sprawdź wersje:

```bash
cmake --version
ninja --version
g++ --version
clang++ --version
```

## Pobranie repozytorium

```bash
git clone https://github.com/KulAndy/cpp-cross-platform-ci.git
cd cpp-cross-platform-ci
```

## Szybki start

### GCC — Debug

```bash
cmake --preset linux-gcc-debug
cmake --build --preset gcc-debug
ctest --preset gcc-debug
```

### Clang — Debug

```bash
cmake --preset linux-clang-debug
cmake --build --preset clang-debug
ctest --preset clang-debug
```

### GCC — Release

```bash
cmake --preset linux-gcc-release
cmake --build --preset gcc-release
ctest --preset gcc-release
```

Pliki wynikowe trafiają odpowiednio do:

```text
build/gcc-debug/
build/clang-debug/
build/gcc-release/
```

## Konfiguracje CMake

Presety są zdefiniowane w `CMakePresets.json`.

| Configure preset | Build/test preset | Kompilator | Tryb | Katalog |
|---|---|---|---|---|
| `linux-gcc-debug` | `gcc-debug` | GCC (`g++`) | Debug | `build/gcc-debug` |
| `linux-clang-debug` | `clang-debug` | Clang (`clang++`) | Debug | `build/clang-debug` |
| `linux-gcc-release` | `gcc-release` | GCC (`g++`) | Release | `build/gcc-release` |

Lista presetów:

```bash
cmake --list-presets
cmake --build --list-presets
ctest --list-presets
```

## Najważniejsze komendy

### Konfiguracja

```bash
cmake --preset linux-gcc-debug
```

### Budowanie

```bash
cmake --build --preset gcc-debug
```

Budowanie z równoległością (Ninja sam dobiera domyślną liczbę zadań):

```bash
cmake --build --preset gcc-debug --parallel
```

### Testy

```bash
ctest --preset gcc-debug
```

Więcej informacji przy błędach:

```bash
ctest --preset gcc-debug --output-on-failure
```

Uruchomienie testów bezpośrednio w katalogu build:

```bash
ctest --test-dir build/gcc-debug --output-on-failure
```

### Ponowne budowanie

Po zmianie kodu źródłowego zwykle wystarczy:

```bash
cmake --build --preset gcc-debug
ctest --preset gcc-debug
```

Nie trzeba ponownie konfigurować projektu po każdej zmianie pliku `.cpp` lub `.hpp`.

### Ręczna konfiguracja bez presetów

```bash
cmake -S . -B build/manual-gcc \
  -G Ninja \
  -DCMAKE_BUILD_TYPE=Debug \
  -DCMAKE_CXX_COMPILER=g++

cmake --build build/manual-gcc --parallel
ctest --test-dir build/manual-gcc --output-on-failure
```

## Uruchamianie programu i testów

```bash
./build/gcc-debug/tinycalc
```

W przypadku innego presetu zmień ścieżkę, np.:

```bash
./build/clang-debug/tinycalc
./build/gcc-release/tinycalc
```

Testy GoogleTest można uruchomić przez CTest:

```bash
ctest --test-dir build/gcc-debug --output-on-failure
```

## Kontrola formatowania i analiza statyczna

Repozytorium zawiera `.clang-format`, `.clang-tidy` i `cppcheck.suppressions`.

Przykładowe sprawdzenie formatowania plików C++ (bez modyfikowania plików):

```bash
find src include tests -type f \( -name '*.cpp' -o -name '*.hpp' \) \
  -print0 | xargs -0 clang-format --dry-run --Werror
```

Automatyczne formatowanie:

```bash
find src include tests -type f \( -name '*.cpp' -o -name '*.hpp' \) \
  -print0 | xargs -0 clang-format -i
```

Przykładowe uruchomienie clang-tidy po konfiguracji i budowaniu:

```bash
clang-tidy src/calculator.cpp \
  -p build/clang-debug \
  -- -I include -std=c++20
```

cppcheck:

```bash
cppcheck \
  --enable=warning,performance,portability \
  --error-exitcode=1 \
  --suppressions-list=cppcheck.suppressions \
  -I include \
  src tests
```

## Czyszczenie

### Wyczyść tylko jeden wariant

```bash
rm -rf build/gcc-debug
cmake --preset linux-gcc-debug
cmake --build --preset gcc-debug
ctest --preset gcc-debug
```

Dla pozostałych konfiguracji analogicznie usuń `build/clang-debug` lub `build/gcc-release`.

### Twarde czyszczenie wszystkich wyników budowania

Uruchom z katalogu głównego repozytorium:

```bash
rm -rf build
```

Następnie skonfiguruj, zbuduj i przetestuj ponownie:

```bash
cmake --preset linux-gcc-debug
cmake --build --preset gcc-debug
ctest --preset gcc-debug
```

To usuwa wyłącznie lokalne wyniki budowania. Nie usuwa źródeł, historii Git ani konfiguracji projektu.

### Pełne odtworzenie lokalnego checkoutu Git (UWAGA)

Poniższe polecenia usuwają wszystkie niezacommitowane zmiany i pliki nieśledzone. Nie używaj ich, jeśli masz pracę do zachowania:

```bash
git reset --hard HEAD
git clean -fdx
```

`git clean -fdx` usuwa również katalog `build/` i inne pliki ignorowane przez Git.

## Jenkins i Docker

W docelowym układzie infrastruktura Jenkinsa jest oddzielona od kodu aplikacji:

- główny `Jenkinsfile` w katalogu głównym repozytorium — wyłącznie Multibranch CI: formatowanie, kompilacja na agentach, analiza statyczna i testy;
- `jenkins-infrastructure/` — Docker Compose, Dockerfile kontrolera i agentów, JCasC oraz Job DSL;
- pipeline wydaniowy — osobny plik w `jenkins-infrastructure/pipelines/`, uruchamiany przez osobny job.

**Uwaga dotycząca stanu repozytorium:** w publicznej gałęzi `main` widocznej podczas przygotowania tego README nie było jeszcze katalogu `jenkins-infrastructure/` ani głównego `Jenkinsfile`. Jeśli masz je lokalnie, dodaj je do repozytorium, aby inni mogli odtworzyć środowisko zgodnie z tą instrukcją. Poniższe komendy zakładają, że katalog `jenkins-infrastructure/` istnieje.

Przejście do katalogu infrastruktury:

```bash
cd jenkins-infrastructure
```

Walidacja konfiguracji Compose (nie uruchamia kontenerów):

```bash
docker compose config
```

Budowanie obrazów i uruchomienie:

```bash
docker compose up -d --build
```

Status kontenerów:

```bash
docker compose ps
```

Logi kontrolera:

```bash
docker compose logs -f jenkins
```

Logi wszystkich usług:

```bash
docker compose logs -f
```

Zatrzymanie kontenerów bez usuwania danych:

```bash
docker compose stop
```

Ponowne uruchomienie zatrzymanych kontenerów:

```bash
docker compose start
```

Restart:

```bash
docker compose restart
```

Zatrzymanie i usunięcie kontenerów oraz sieci (dane w nazwanym wolumenie pozostają):

```bash
docker compose down
```

Ponowne uruchomienie po `down`:

```bash
docker compose up -d
```

### Twarde czyszczenie Jenkinsa

**UWAGA: usuwa dane kontrolera Jenkins**, w tym joby, historię buildów, konfigurację, credentials i dane zapisane w `jenkins_home`.

```bash
docker compose down --volumes --remove-orphans
docker compose up -d --build
```

Nie wykonuj `down --volumes`, jeśli chcesz zachować konfigurację Jenkinsa. Klucze SSH, pliki konfiguracyjne i inne bind-mounty w katalogu projektu nie są usuwane przez tę komendę.

### Dostęp do interfejsu

Po uruchomieniu otwórz:

```text
http://localhost:8080
```

Dane administratora powinny pochodzić ze zmiennych środowiskowych wymaganych przez `compose.yaml` lub z lokalnego pliku `.env`. Nie commituj haseł ani prywatnych kluczy do Git.

## Rozwiązywanie problemów

### `volumes must be a mapping`

Główna sekcja `volumes:` musi być mapą nazwanych wolumenów, np.:

```yaml
volumes:
  jenkins_home: {}
```

Lista montowań należy do `services.<nazwa>.volumes`.

### Zmiana Dockerfile lub konfiguracji agenta

```bash
docker compose up -d --build
```

### Jenkins nie wczytuje JCasC / Job DSL

Sprawdź:

```bash
docker compose logs --tail=200 jenkins
docker compose config
```

Zweryfikuj, czy pliki istnieją i czy ścieżki montowania w `compose.yaml` zgadzają się z `CASC_JENKINS_CONFIG` oraz ścieżką pliku DSL.

## Bezpieczeństwo

- Nie commituj `.env`, haseł, tokenów ani prywatnych kluczy SSH.
- Nie wyświetlaj sekretów w logach pipeline'u.
- Dla publikowania wydań używaj Jenkins Credentials.
- Weryfikuj tag wydania przed rozpoczęciem publikacji.
