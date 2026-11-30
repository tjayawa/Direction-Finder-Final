# Direction-Finder-Final

Finds the direction of the displacement of 2 Locations.

## The Problem

Nowadays, there are too many buildings and roads for 
people to know direction. Everyone follows a set of
instructions to get from A to B, but nobody know the
direction to get there. While we have compasses, we
have no idea how to use them nor how to find the bearing.

## How It Works

- Ask users in the left Panel for 2 Locations, start and end.
- For each location asks a Name, its latitude and longitude
- Using the Initial Bearing Formula and the coordinates of Start and End, calculates the direction
- Outputs in the Right Panel:
- Direction from [Start] to [End]

  [Drawn Compass with Direction]

  [Bearing]° [Compass Reference]

![System Diagram](https://github.com/tjayawa/Direction-Finder-Final/blob/main/doc/DIagram.png)

## Tech Stack

- **Language:** Java
- **Libraries:** javax.swing.*, java.net.*, java.util.*
- **External tools:** Google Maps Api, Flatlaf, Json

## Setup

```java
git clone git@github.com:tjayawa/Direction-Finder-Final.git
cd direction-finder/src
javac -cp "../lib/*" *.java
```
Or Download the following from the Releases

- Source Code (In both Jar File and Exe Zip File)
  - Put it into your IDE as a project folder

- Jar File

- Exe Zip File
  - Unzip the file

## Usage

How to actually run the thing, with examples.

- Git Clone
```java
java -cp "../lib/*" DirectionFinder.java
```

- Source Code
  - Run within IDE

- Jar File
  - Double click it if you have JDK installed
  - Or to run it in terminal
```terminal
java -jar DirectionFinder.java
```

- Exe zip file
  - Double Click the Exe


## MVP

https://github.com/tjayawa/Direction-Finder-MVP

## Yt Link

https://youtu.be/aGwtb75Kv7I

## Author

Thevin Jayawardena, https://github.com/tjayawa
