# Address Parser POC

This is a proof of concept for parsing addresses using libpostal/jpostal. The program reads a JSON file containing an address and parses it into components like street, number, city, etc.

## Dependencies

### System Dependencies

1. Java Development Kit (JDK) 16 or later:

```bash
# On macOS with Homebrew
brew install openjdk@17

# After installation, set up the system-wide link
sudo ln -sfn /opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk /Library/Java/JavaVirtualMachines/openjdk-17.jdk
```

2. Maven:

```bash
# On macOS with Homebrew
brew install maven
```

3. Install libpostal (version >= 0.3.3):

```bash
# On Ubuntu/Debian
sudo apt-get install curl autoconf automake libtool pkg-config
# On Mac
brew install curl autoconf automake libtool pkg-config

# Then install libpostal
git clone https://github.com/openvenues/libpostal
cd libpostal
./bootstrap.sh
./configure --datadir=/tmp
make
sudo make install

# On Linux it's probably a good idea to run
sudo ldconfig
```

4. Install jpostal:

```bash
git clone https://github.com/openvenues/jpostal
cd jpostal
./gradlew build

# Copy the native library to the system library path
sudo cp build/libs/jpostal/shared/libjpostal.dylib /usr/local/lib/
```

### Java Dependencies

The project uses the following Java dependencies (managed by Maven):

- com.fasterxml.jackson.core:jackson-databind - For JSON parsing
- com.mapzen.jpostal:jpostal - For address parsing

## Project Setup

1. Create the lib directory and copy jpostal.jar:

```bash
mkdir -p lib
cp jpostal/build/libs/jpostal.jar lib/
```

2. Build the project:

```bash
mvn clean package
```

## Running the Program

The program takes a JSON file as input. The JSON file should have the following structure:

```json
{
  "documents": [
    {
      "fields": {
        "address": {
          "value": "BALCARCE 50 1 A - CONGRESO - CIUDAD DE BUENOS AIRES"
        }
      }
    }
  ]
}
```

To run the program:

```bash
java -Djava.library.path=/usr/local/lib -cp "target/address-parser-poc-1.0-SNAPSHOT-jar-with-dependencies.jar:lib/jpostal.jar" com.belo.AddressParserApp test.json
```

## Example Output

```
Original address: BALCARCE 50 1 A - CONGRESO - CIUDAD DE BUENOS AIRES

Parsed components:
road: balcarce
house_number: 50 1 a
city: congreso
state_district: ciudad de buenos aires
state: ciudad de buenos aires
```

## Troubleshooting

1. If you get `java.lang.UnsatisfiedLinkError: no jpostal in java.library.path`, make sure:

   - libpostal is installed correctly
   - jpostal native library is built and copied to /usr/local/lib
   - You're running the program with `-Djava.library.path=/usr/local/lib`

2. If you get `ClassNotFoundException`, make sure:
   - jpostal.jar is in the lib directory
   - You're including both the jar-with-dependencies and jpostal.jar in the classpath
