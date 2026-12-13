# REFLECTION

and two or three sentences on what you'd do differently next time. Evidence beats adjectives: show the prompt, show the code, show what the AI model produced.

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

## Reflection 

For the first task or entry I was getting my feet wet using Zoo Code and ran into some issues with my vagueness related to certain concepts. The prompts and important diffs can be seen above. I started by prompting the model to change what I already had in GamePanel.java in order to add a game panel that could draw each of my sprites in accordance with a sorted list based on z values while also maintaining a 4:3 aspect ratio. Because this was one of the beginning prompts it was able to complete the task pretty quickly and accurately. I tested it using its built in main method just to check with some arbitrary squares and that worked visually. Next I wanted to seperate the classification of objects into its own file so other game objects could extend the class. What this did was create a new file with irrelevant code, what it thought I meant was a game object literally and not a java class. I rejected this diff and restored using the deny and restore button after the task finished. Then I followed up with the third prompt asking for it to do the same task but with the clarification that I wanted to move the Sprite.java class into its own file. After this it correctly seperated the class and I removed the test main method in GamePanel.java. In terms of what I would do differently next time I would definitely clarify my prompting especially when it can be easily confused with game terminology. Because the project is about making a game it makes sense to clarify often and clearly about confusing topics. It is a common thing in human speech for you to assume something or someone knows what you are talking about, but that's not always the case. I will probably take care to give proper context in addition to better ways to share more literal context so that it doesn't use quite as many resources and works faster next time as well. 
