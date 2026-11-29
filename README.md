# Direction-Finder-Final

Finds the direction of the displacement of 2 Locations.

## The Problem

The map apps and their directions have always been confusing to me and people I know. I have found myself walking in the opposite direction several times. Several times my dad passes the entrance to restaurant because the map defaults to "You're here" when you get too close to the destination.

## How It Works

- Ask users for 2 Locations, start and end, in the format of "(Latitude, Longitude)" (Which is how google map represents the geolocation)
- Using the Initial Bearing Formula, calculates the direction
- Outputs
  "Direction from [Start] to [End]
  [Drawn Compass with Direction]
  [Bearing]° [Compass Reference]"

![System diagram](docs/diagram.png)

## Tech Stack

- **Language:** Java
- **Libraries:** javax.swing.*, java.net.*, java.util.*
- **External tools:** Google Maps Api, Flatlaf, Json

## Setup

```java
git clone https://github.com/your-username/direction-finder.git
cd direction-finder
javac Main.java Location.java Bearing.java
```

## Usage

How to actually run the thing, with examples.

```java
java Main
```

## MVP

https://github.com/tjayawa/Direction-Finder-MVP

## Author

Thevin Jayawardena, https://github.com/tjayawa
