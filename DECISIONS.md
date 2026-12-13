
# DECISIONS
Logan Myers

I will not be using the starter code for this project.

## Extra Feature
Saving and loading feature which can be accessed from the main menu and at save points on the map. Saving and loading for this game will keep track of player state and location and will be restricted to specific rooms which should be easy to implement. Saving would also restore health and will function as a safe room. Testing for saving will mean testing that the save file is correctly formatted and can be read when loading and visually that the states match when loading a save.

| # | Step | Oracle |
| :---: | :--- | :---: |
| 1 | Visible player with movement and jumping | eyes |
| 2 | Collision and platforms | test |
| 3 | Shooting | test, eyes |
| 4 | Enemy and player health | test, eyes |
| 5 | Title screen, HUD, win and lose screen | run, eyes |
| 6 | Room transitions and the second enemy | eyes, run, test |
| 7 | Boss room and boss, win condition | eyes, run |
| 8 | Saving room with save to file | test |
| 9 | Loading a saved file | test, run |
| 10 | Additional sprites and animations | eyes |
| 11 | Any additional content I want to add which are stretch features | any |

## Tour

Here is the short tour for the game. The game has 9 rooms each of which can be accessed at any point. The game is very short and all of the features below are readily visible from a short time playing the game. Zombies are in almost every level and bats are past level 3. The animations can also be seen. There are two save rooms, one before the final boss, and one half way through the levels. There are collectible items in rooms along with item pickups which drop from enemies. For the twist a blue stone on a pedestal can be found, when interacting with it with E you will create a save which can be loaded when dying or from the continue button on the main menu.

| Requirement | Where to See It |
| :---: | :--- |
| Two Kinds of Opponents | Zombies and Bats, in each level. |
| Three Kinds of Things in the World | Platforms which you can jump up to, but not pass down through, healing items which can drop from enemies, leather armor in the first item room. |
| Three Stages | Will include many rooms connected by doorways, each could be contextualized as a "level." |
| Animation | Player has walking animations. Zombies also have walking animations. Bats have flying animations. |
| Twist | Saving and loading mechanics at safe rooms. |

## Entries

## Task 1: Creating the Canvas and Rendering a placeholder player. (rejected DIFF)
Prompt: Modify the file GamePanel.java to implement a Swing game panel that will render lists of sprites with positions according to a Z-buffer. The panel should have a variable size, but ultimately the game should always render in a 4:3 aspect ratio scaled up to fit in the window.
Diff: Only modified GamePanel.java (+231 -5), created methods for managing sprites in a list, a Sprite class, and a self contained main method for testing.
Decision: Save
Reason: After running the program a window did appear and followed the letterboxing rules and so far seems to have implemented sprite objects correctly.

Prompt: Seperate the other objects into their own classes so that objects like players, solid objects, enemies, etc can easily interact and so developers can read and modify them more easily.
Diff: Created Entity.java (+34 -0), created a brand new file with irrelevant code so I just rejected it.
Decision: Deny
Reason: The model misinterpreted objects as the games conceptual objects rather than Java Objects.

Prompt: By Objects I meant Java Objects. These objects include the Sprite class. Rewrite the sprite class into its own file.
Diff: Created Sprite.java (+70 -0), shortly after removed the old code from GamePanel.java. The file contains 1:1 the code from GamePanel.java
Decision: Save
Reason: The previously working sprite class now extracted provided consistent results from the last implementation. The diff of Sprite.java matched the loss in GamePanel.java and looking inside GamePanel.java the Sprite class was removed.

## Task 2: Update the gamePanel to fit the new implementation of Sprite.java and GameObject.java
Prompt: Modify the gamePanel class to accomidate the new Sprite.java and GameObject.java classes. Also in Main.java create a small test scene that shows the test-player.png somewhere on the screen. Also fix the test cases in GameObjectTest for the changes in the sprite class.
Diff: gamePanel had its sprite constructors and methods switched to GameObjects and the List was changed to use GameObjects as well, main was updated with a working test scene, and the JUnit tests were also updated to match the new format.
Decision: Save
Reason: All of the code that was changed was changed to fit the new usage of GameObjects instead of sprites for rendering conditionally if they had a sprite. Also after running and looking at the new JUnit test cases they seem to be working correctly and the main test scene also appears correct.

## Task 3: Add test files for all of the code that I wrote
Prompt: Write JUnit test cases in new files named with the class they are testing plus Test (for example Example.java -> ExampleTest.java) for the files Physics.java, Viewport.java, and BoxCollider.java.
Diff: A new BoxColliderTest file (+303 -0), A new ViewportTest file (+194, -0), and a new PhysicsTest file (+345, -0)
Decisions: After spot checking the tests and looking at the names of each test, most seem helpful on verifying the logic of each file, there were some holes and in these cases I asked for them to be filled or fixed. 
Reason: The test cases for the most part seemed helpful and also fit with my desired logic for each of the files. After running all of the test cases passed as well.

### Task 4: Add a Camera feature
Prompt: Add a camera feature. A camera is a top-left position of the visible 640x480 slice of the room, in world pixels, every tick it should center on the player and clamp to the room's pixel bounds. If a room is smaller than the screen it should get centered instead. (RoomData needs to expose the rooms pixel width and height which it can compute from the TILE and grid size)
Diff: RoomData.java (+4, -1), Camera.java (+42, -0), Renderer.java (+2, -1), Player.java (+1, -0), GamePanel.java (+4, -1), Game.java (+3, -0). Mainly made Camera.java which includes a position which clamps to the levels edges.
Decisions: Save
Reason: After running the game the camera does indeed clamp to the edges of the level on every side. When loading a level smaller than the camera size it also does the centering correctly.

### Task 5: Adding doors that bridge levels
Prompt: Add doors to the game. A door is a non-solid GameObject with a collider, placed from a digit in the room file (1 to 9). It needs its id in the room and where it leads. The links should be in one res/world.txt (start: 1 hall: 1) means that door 1 of start connects to door 1 of hall. These should be loaded into a World object which will store the worldstate. Input should lock and the screen should fade out when entering a door. While fully black Game should call loadRoom with the target room and the player should appear standing at the partner doors position (standing next to it, to the right if the door is on the left edge of the room and vice versa) The screen should then fade in and input should come back.
Diff: DoorEdge.java (+10, -5), Door.java (+86, -0), World.java (+57, -0), RoomData.java (+5, -1), RoomLoader.java (+28, -9), InputManager.java (+12, -0), GamePanel.java (+11, -0), Player.java (+1, -0), Game.java (+65, -5), World.txt (+1, -0), WorldTest.java (+17, -0), DoorTest.java (+47, -2). Many of the edited files have additional lines just to expose or update states. Doors and World are new and RoomLoader was changed to include the new objects.
Decision: Save (Except for the rooms)
Reason: After creating rooms (which the model couldn't grasp) and running the program the rooms connected correctly and so far the tests both visually and programmatically work. There was a small bug with the fade not working, but I went in and fixed it manually.

### Task 6: Adding a zombie enemy that can kill you
Prompt: Add a zombie enemy along with a enemy type whether that be a class or something similar that all enemies can share some features. The zombie should simply spawn using a 'Z' on the room parser/loader and should walk towards the player as soon as it is within a certain distance of the player, when it gets shot it should stop moving temporarily and take damage. It can die if it drops below 0 health. Make sure to take into account the whole project scrope to understand how a zombie enemy may fit in.
Diff: Added an enemy class and a zombie class. Modified the room parser to include 'Z' and spawns a zombie there.
Decision: Keep
Reason: The implementation looked clean and it was fairly simple. The zombie follows the player and can die. It also freezes temporarily when taking damage.

### Task 7: Game over screen
Prompt: Create a game over screen when the player isDead(), this should be a black screen with GAME OVER text and a RESTART and QUIT button. Restart will eventually load from the latest save, but for now just restart the game loop from the first room. The quit button should exit the program for now. Add a delay value after the player dies so down the line an animation can be added, but keep it at 0 for now.
Diff: GamePanel.java (+88, -1) and Game.java (+36, -6)
Decision: Save
Reason: The gamepanel was modified to have a game over state that handles mouseinput to restart or choose exit, which as of now fulfill their purpose. It also correctly sends the screen when the play loses all of their health.

## Task 8: Add saving and loading
Prompt: Add saving and loading. This should record the player state into some kind of file which can be loaded from in the main menu and at save stones, or when you die in order to restore the state to the last saved time. There should only be 1 save slot so continue button and dying should both continue from the last saved state. If there isn't one it should restart from the base game state.
Diff: Made the SaveData.java file and edited Player.java, Game.java, and GamePanel.java to integrate with the current systems and a test file SaveDataTest.java
Decision: Save
Reason: It correctly wired the saving and loading systems into the start screen and the save stones. After testing by saving and dying it restarted from the correct game state. Saving closing the game and pressing continue also worked. 

# Note
Many of the prompts where very complicated and required refining my prompt, but I only included one of these otherwise this file would be very long.
