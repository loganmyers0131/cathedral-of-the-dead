Worked on Player.java, PlayerData.java, Vector2.java, BoxCollider.java before any prompting.

## Task 1: Creating the Canvas and Rendering a placeholder player.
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

### Written without prompting
Started writing a GameObject.java class which is a general class which can retrieve sprites for many types of gameObject.
Wrote an enum called layers which tracks GameObject layers and stores a default Z value.
Finished writing GameObject which involved completely changing how Colliders and Sprites are stored and interacted with.
I removed the test main method after writing my own version in main.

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