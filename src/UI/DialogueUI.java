package UI;

import java.util.ArrayList;
import java.util.List;

import org.newdawn.slick.Color;
import org.newdawn.slick.Font;
import org.newdawn.slick.GameContainer;
import org.newdawn.slick.Graphics;
import org.newdawn.slick.Input;
import org.newdawn.slick.geom.Rectangle;
import org.newdawn.slick.state.StateBasedGame;

public class DialogueUI {

    private static final int MAX_LINES_VISIBLE = 5;
    private static final int LINE_HEIGHT = 25;
    private static final int CHAR_SPEED = 2; 
    
    private String speakerName = "";
    private String fullText = "";
    private int currentCharIndex = 0;

    private boolean active = false;
    
    private List<String> preparedLines = new ArrayList<>();
    private boolean needsWrap = false; 


    private Color backgroundColor = new Color(0, 0, 0, 180);
    private Color borderColor = new Color(255, 255, 255);
    private Color textColor = new Color(220, 220, 220);

    private Rectangle dialogueBox;
    
    private boolean showingChoices = false;
    private List<String> choices = new ArrayList<>();
    private int selectedChoiceIndex = 0;
    private Runnable[] choiceActions;

    public DialogueUI(int screenWidth, int screenHeight) {
        int boxWidth = screenWidth - 200;
        int boxHeight = 220;
        int boxX = 100;
        int boxY = screenHeight - boxHeight - 30;
        dialogueBox = new Rectangle(boxX, boxY, boxWidth, boxHeight);
    }


    public void showDialogue(String name, String text) {
        this.speakerName = name != null ? name : "";
        this.fullText = text != null ? text : "";
        this.currentCharIndex = 0;
        this.active = true;

        preparedLines.clear();     // on invalide l’ancien wrap
        needsWrap = true;          // wrap à régénérer au prochain render
    }

    public void hideDialogue() {
        active = false;
        showingChoices = false;
        choices.clear();
        choiceActions = null;
        currentCharIndex = 0;
    }


    public boolean isActive() {
        return active;
    }


    public void update(int delta) {
        if (!active || fullText == null) return;
        
        if (showingChoices) return;

        if (currentCharIndex < fullText.length()) {
            currentCharIndex = Math.min(fullText.length(), currentCharIndex + CHAR_SPEED);
        }
    }
    
    
    public void render(Graphics g, GameContainer gc) {
        if (!active) return;

        drawDialogueBox(g);
        renderDialogueText(g);
        renderSpeakerName(g);

        if (showingChoices) {
            renderChoices(g);
        }
    }

    
    private void renderChoices(Graphics g) {
        float startX = dialogueBox.getX() + 40;
        float startY = dialogueBox.getY() + dialogueBox.getHeight() - (choices.size() * LINE_HEIGHT) - 15;

        for (int i = 0; i < choices.size(); i++) {
            boolean selected = (i == selectedChoiceIndex);
            g.setColor(selected ? Color.yellow : Color.white);
            g.drawString((selected ? "> " : "  ") + choices.get(i), startX, startY + i * LINE_HEIGHT);
        }
    }


    private void drawDialogueBox(Graphics g) {
        g.setColor(backgroundColor);
        g.fill(dialogueBox);
        g.setColor(borderColor);
        g.draw(dialogueBox);
    }

    private void renderSpeakerName(Graphics g) {
        if (speakerName == null || speakerName.isEmpty()) return;
        g.setColor(Color.white);
        g.drawString(speakerName + " :", dialogueBox.getX() + 25, dialogueBox.getY() + 10);
    }

    private void renderDialogueText(Graphics g) {
        // S’assure que preparedLines est prêt une fois pour toutes
        ensureWrapped(g);

        // Construit les lignes visibles en fonction du nombre de caractères “tapés”
        List<String> visible = buildVisibleFromPrepared(currentCharIndex);

        // On ne dessine que les 5 dernières
        int from = Math.max(0, visible.size() - MAX_LINES_VISIBLE);
        float y = dialogueBox.getY() + 45;

        g.setColor(textColor);
        for (int i = from; i < visible.size(); i++) {
            g.drawString(visible.get(i), dialogueBox.getX() + 25, y);
            y += LINE_HEIGHT;
        }

        // Curseur clignotant si tout le texte est affiché ET qu’on n’est pas en menu de choix
        if (!showingChoices && isFullyDisplayed()) {
            int blink = (int) ((System.currentTimeMillis() / 400) % 2);
            if (blink == 0) {
                g.setColor(Color.yellow);
                g.drawString("▼",
                    dialogueBox.getX() + dialogueBox.getWidth() - 30,
                    dialogueBox.getY() + dialogueBox.getHeight() - 40
                );
            }
        }
    }


    private List<String> wrapText(String text, Graphics g, int maxWidth) {
        List<String> lines = new ArrayList<>();
        if (text == null || text.isEmpty()) return lines;

        Font font = g.getFont();
        String[] paragraphs = text.split("\n"); // gestion propre des retours à la ligne

        for (String paragraph : paragraphs) {
            String[] words = paragraph.split(" ");
            StringBuilder currentLine = new StringBuilder();

            for (String word : words) {
                if (word.isEmpty()) continue; // éviter les espaces multiples
                String testLine = (currentLine.length() == 0) ? word : currentLine + " " + word;

                // 🔹 Si le mot dépasse la largeur max
                if (font.getWidth(testLine) > maxWidth) {
                    // Si la ligne actuelle est vide => on doit forcer un découpage du mot long
                    if (currentLine.length() == 0) {
                        lines.addAll(forceBreakWord(word, font, maxWidth));
                    } else {
                        lines.add(currentLine.toString());
                        currentLine = new StringBuilder(word);
                    }
                } else {
                    currentLine = new StringBuilder(testLine);
                }
            }

            // ajoute la dernière ligne du paragraphe
            if (!currentLine.isEmpty()) {
                lines.add(currentLine.toString());
            }
        }

        return lines;
    }
    
    private List<String> forceBreakWord(String word, Font font, int maxWidth) {
        List<String> parts = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        for (char c : word.toCharArray()) {
            current.append(c);
            if (font.getWidth(current.toString()) > maxWidth) {
                // Retire le dernier caractère trop large
                current.deleteCharAt(current.length() - 1);
                parts.add(current.toString());
                current = new StringBuilder().append(c); // recommence avec le caractère qui déborde
            }
        }

        if (!current.isEmpty()) parts.add(current.toString());
        return parts;
    }


    public boolean isFullyDisplayed() {
        return currentCharIndex >= fullText.length();
    }
    
    public void showChoices(String speaker, String text, List<String> options, Runnable... actions) {
        this.speakerName = speaker;
        this.fullText = text != null ? text : "";
        this.currentCharIndex = fullText.length();
        this.active = true;

        this.showingChoices = true;
        this.choices.clear();
        this.choices.addAll(options);
        this.choiceActions = actions;
        this.selectedChoiceIndex = 0;

        preparedLines.clear();
        needsWrap = true;
    }

    
    public void handleInput(Input input) {
        if (!showingChoices) return;

        if (input.isKeyPressed(Input.KEY_UP)) {
            selectedChoiceIndex = Math.max(0, selectedChoiceIndex - 1);
        } else if (input.isKeyPressed(Input.KEY_DOWN)) {
            selectedChoiceIndex = Math.min(choices.size() - 1, selectedChoiceIndex + 1);
        } else if (input.isKeyPressed(Input.KEY_ENTER) || input.isKeyPressed(Input.KEY_SPACE)) {
            if (choiceActions != null && selectedChoiceIndex < choiceActions.length) {
                choiceActions[selectedChoiceIndex].run();
            }

            showingChoices = false;
            choices.clear();
            choiceActions = null;

            needsWrap = true;
        }
    }

    
    public boolean isShowingChoices() {
        return showingChoices;
    }

    private void ensureWrapped(Graphics g) {
        if (!needsWrap) return;
        preparedLines.clear();
        int effectiveMaxTextWidth = (int) dialogueBox.getWidth() - 50;
        preparedLines.addAll(wrapText(fullText, g, effectiveMaxTextWidth));
        needsWrap = false;
    }

    private List<String> buildVisibleFromPrepared(int chars) {
        List<String> visible = new ArrayList<>();
        int remaining = Math.max(0, Math.min(chars, fullText.length()));
        for (String line : preparedLines) {
            if (remaining <= 0) break;
            int take = Math.min(line.length(), remaining);
            visible.add(line.substring(0, take));
            remaining -= take;
        }
        return visible;
    }
    
    

}
