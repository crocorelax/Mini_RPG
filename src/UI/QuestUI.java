package UI;

import java.util.Collection;

import org.newdawn.slick.Color;
import org.newdawn.slick.Font;
import org.newdawn.slick.Graphics;

import Model.quest.KillQuest;
import Model.quest.Quest;
import Model.quest.QuestManager;

public class QuestUI {

    private static final int MARGIN_RIGHT = 20;
    private static final int MARGIN_TOP = 20;
    private static final int LINE_HEIGHT = 22;

    public void render(Graphics g, int screenWidth) {
        Collection<Quest> quests = QuestManager.getInstance().getActiveQuests();
        if (quests.isEmpty()) return;

        Font font = g.getFont();
        int y = MARGIN_TOP;

        g.setColor(Color.white);
        g.drawString("[Quêtes]", screenWidth - font.getWidth("[Quêtes]") - MARGIN_RIGHT, y);
        y += LINE_HEIGHT;

        for (Quest quest : quests) {
            String text;

            if (quest instanceof KillQuest q) {
                text = q.getDescription() + " : " +
                        q.getCurrentCount() + "/" + q.getTargetCount();
            } else {
                text = quest.getDescription();
            }

            if (quest.isCompleted()) {
                text += " ✅";
                g.setColor(new Color(0, 255, 0));
            } else {
                g.setColor(Color.white);
            }

            int textWidth = font.getWidth(text);
            g.drawString(text, screenWidth - textWidth - MARGIN_RIGHT, y);
            y += LINE_HEIGHT;
        }
    }
}
