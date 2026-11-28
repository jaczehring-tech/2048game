Java 2048 Game: A terminal version of the online game 2048 that has some custom rules you can apply.

Problem: I like playing the online version of 2048, but I have yet to find a custom version that lets you adjust the amount of rows and columns however I want that doesn't have have some bugs, so I made my own version so I can add that alongside anything else I want.

How it Works: Repeatedly shows the menu until you start a game, then makes a new 2D int array to track the tiles. Add 2 random tiles and show board to start. For the rest of the game, user inputs their move, slide tiles accordingly, check for a game over and stop the game if it happened, check if a 2048 tile is present and show a congratulatory message if so, then add a random tile if possible, print board, and repeat.

Tech Stack: 
- Java for core logic
- Scanner for user input
- ArrayList to manage random tile additions

HOW TO RUN: You must have installed java version 14 or higher. Copy the url for this repo under the green "<> Code" button, then open a terminal and navigate to the folder you want to copy to. Run "git clone [URL]" where [URL] is replaced with the url you copied. Then, navigate into the repo you just cloned, and run "javac Game2048.java". Then, run "java Game2048" to play.
If everything ran correctly, you should see a menu that looks like this:

- Java 2048 -

1) New Game
2) Enable Custom Settings
3) Quit

What would you like to do? 

From here, you can simply navigate the menu by inputing the the numbers shown, and you will receive instructions for any other forms of input.

ROAD MAP: Showing Grid Logic [X] -> Random Tile Logic [X] -> Sliding Tile Logic [X] -> Combining Tile Logic [X] -> Game Over Logic [X] -> Menu and Replays [X] -> Adjustable Rows/Columns [X] -> Small Custom Settings Menu [X] -> High Score [X] -> Victory Message [X] -> Saving & Loading Games []

Walkthrough Video Link: https://drive.google.com/file/d/18NJHmddR7nRg8FjgnOL1HoBXIVL-pmsi/view?usp=sharing 
