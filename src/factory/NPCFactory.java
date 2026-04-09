package factory;

import java.util.List;
import org.newdawn.slick.SlickException;

import Model.AnimationSet;
import Model.Rarity;
import Model.entities.EntityState;
import Model.entities.npc.*;
import Model.rooms.SpawnPoint;

public class NPCFactory {

    public enum NPCType { SIMPLE }
    public enum DecoratorType { DIALOGUE, QUEST_GIVER }

    public static NPC createFromSpawn(SpawnPoint sp) throws SlickException {
        return switch (sp.getSubType()) {
            case "Gabriel Tutoriel" -> createGabrielTutoriel(sp);
            case "Marcus le Fermier" -> createMarcus(sp);
            case "Pierre le Pecheur" -> createPierre(sp);
            case "Léo l’Aventurier" -> createLeo(sp);
            case "Hibou Sagesse" -> createHibou(sp);
            default -> createBasicNPC(sp);
        };
    }

    private static NPC createGabrielTutoriel(SpawnPoint sp) throws SlickException {
        var data = getNPCData(sp.getSubType());
        var anim = createAnimationsForNPC(data.basePath, data.spriteSize, data.scale);

        NPC gabriel = new SimpleNPC(
            data.name, sp.getX(), sp.getY(),
            data.width, data.height,
            data.rarity, anim
        );

        gabriel = new DialogueNPCDecorator(
            gabriel,
            """
            Bonjour aventurier ! Je suis Gabriel, ton guide dans ce monde.
            Je peux t'expliquer les bases, te donner une mission, ou simplement discuter.
            """,
            """
            🕹️ Contrôles de base :
            - ZQSD : se déplacer
            - Flèches : attaquer
            - I : ouvrir l’inventaire
            - 1, 2, 3 : utiliser les consommables
            Bon courage, héros !
            """
        );

        gabriel = new QuestGiverNPCDecorator(gabriel, "Quest1");

        gabriel = new ChoiceMenuNPCDecorator(gabriel);

        gabriel = new EvolvingNPCDecorator(
            gabriel,
            player -> player.hasFlag("Quest1Finished"),
            () -> {
                NPC nextNPC = new SimpleNPC(
                    data.name, sp.getX(), sp.getY(),
                    data.width, data.height,
                    data.rarity, anim
                );

                nextNPC = new DialogueNPCDecorator(
                    nextNPC,
                    """
                    Merci encore pour ton aide !
                    Mais évite la caverne à l’est, les gobelins y rôdent.
                    Reviens quand tu seras plus fort !
                    """
                );
                
                return new EvolvingNPCDecorator(
                    new ChoiceMenuNPCDecorator(nextNPC),
                    p -> p.getLevel() >= 3,
                    () -> {
                        NPC strongGabriel = new SimpleNPC(
                            data.name, sp.getX(), sp.getY(),
                            data.width, data.height,
                            data.rarity, anim
                        );

                        strongGabriel = new DialogueNPCDecorator(
                            new QuestGiverNPCDecorator(strongGabriel, "Quest2"),
                            "Ah, te revoilà ! Tu sembles plus fort maintenant. J’ai une autre mission pour toi."
                        );

                        return new ChoiceMenuNPCDecorator(strongGabriel);
                    }
                );
            }
        );

        return gabriel;
    }

    private static NPC createMarcus(SpawnPoint sp) throws SlickException {
        var data = getNPCData(sp.getSubType());
        var anim = createAnimationsForNPC(data.basePath, data.spriteSize, data.scale);

        NPC marcus = new SimpleNPC(
            data.name, sp.getX(), sp.getY(),
            data.width, data.height,
            data.rarity, anim
        );

        marcus = new DialogueNPCDecorator(
            marcus,
            """
            Ohla ! Calmos l'ami...
            Je ne suis pas un sauvage comme les autres proches de la caverne.
            Les récoltes se portent bien cette année.
            """
        );

        return marcus;
    }

    private static NPC createPierre(SpawnPoint sp) throws SlickException {
        var data = getNPCData("Pierre le Pecheur");
        var anim = createAnimationsForNPC(data.basePath, data.spriteSize, data.scale);

        NPC pierre = new SimpleNPC(
            data.name, sp.getX(), sp.getY(),
            data.width, data.height,
            data.rarity, anim
        );

        pierre = new DialogueNPCDecorator(
            pierre,
            """
            Salut ! Moi c’est Pierre. Si t’aimes le poisson frais, t’es au bon endroit !
            Je passe mes journées à pêcher près du vieux pont.
            """,
            """
            🎣 Astuce pêche :
            - Trouve une canne à pêche.
            - Utilise-la près d’un point d’eau.
            - Appuie sur ESPACE quand le poisson mord !
            Simple, non ?
            """
        );

        pierre = new ChoiceMenuNPCDecorator(pierre);
        return pierre;
    }

    private static NPC createLeo(SpawnPoint sp) throws SlickException {
        var data = getNPCData("Léo l’Aventurier");
        var anim = createAnimationsForNPC(data.basePath, data.spriteSize, data.scale);

        NPC leo = new SimpleNPC(
            data.name, sp.getX(), sp.getY(),
            data.width, data.height,
            data.rarity, anim
        );

        leo = new DialogueNPCDecorator(
            new QuestGiverNPCDecorator(
                leo,
                "Quest_Hunt_Wolves"
            ),
            """
            Salut à toi ! Je suis Léo, un aventurier comme toi.
            Si t’as envie d’un peu d’action, j’ai une mission qui pourrait t’intéresser.
            """
        );

        leo = new ChoiceMenuNPCDecorator(leo);
        return leo;
    }

    // ======================================================
    // 🦉 HIBOU SAGESSE : tutoriel complet
    // ======================================================
    private static NPC createHibou(SpawnPoint sp) throws SlickException {
        var data = getNPCData("Hibou Sagesse");
        var anim = createAnimationsForNPC(data.basePath, data.spriteSize, data.scale);

        NPC hibou = new SimpleNPC(
            data.name, sp.getX(), sp.getY(),
            data.width, data.height,
            data.rarity, anim
        );

        hibou = new DialogueNPCDecorator(
            hibou,
            """
            Houu houu... jeune aventurier.
            La sagesse ne s’obtient pas par la force, mais par la curiosité.
            """,
            """
            🦉 Guide du Sage :
            - ZQSD : marcher
            - I : ouvrir ton inventaire
            - M : carte du monde
            - F : interagir avec les objets
            - P : consulter ton profil
            Explore, observe, apprends.
            """
        );

        return new ChoiceMenuNPCDecorator(hibou);
    }

    private static NPC createBasicNPC(SpawnPoint sp) throws SlickException {
        var defaultDecorators = List.of(
            new DecoratorConfig(DecoratorType.DIALOGUE, "Salut ! Je n’ai rien de spécial à dire.")
        );

        return createNPC(NPCType.SIMPLE, sp.getX(), sp.getY(), 32, 32, sp.getSubType(), defaultDecorators);
    }

    public static NPC createNPC(NPCType type, float x, float y, int width, int height,
                                String name, List<DecoratorConfig> decoratorsConfig) throws SlickException {

        NPCData data = getNPCData(name);
        AnimationSet anim = createAnimationsForNPC(data.basePath, data.spriteSize, data.scale);

        NPC npc = switch (type) {
            case SIMPLE -> new SimpleNPC(data.name, x, y, data.width, data.height, data.rarity, anim);
        };

        for (DecoratorConfig config : decoratorsConfig)
            npc = applyDecorator(npc, config);

        return npc;
    }

    private record NPCData(String name, int width, int height, Rarity rarity, String basePath, int spriteSize, float scale) {}

    private static NPCData getNPCData(String name) {
        return switch (name) {
            case "Gabriel Tutoriel" ->
                new NPCData("Gabriel Tutoriel", 32, 32, Rarity.COMMON, "Ressources/PNG/Swordsman_lvl3", 64, 3.0f);
            case "Marcus le Fermier" ->
                new NPCData("Marcus le Fermier", 32, 32, Rarity.COMMON, "Ressources/PNG/NPC/Orc3", 32, 1.8f);
            case "Pierre le Pecheur" ->
                new NPCData("Pierre le Pecheur", 32, 32, Rarity.COMMON, "Ressources/PNG/NPC/Fisherman", 32, 1.8f);
            case "Léo l’Aventurier" ->
                new NPCData("Léo l’Aventurier", 32, 32, Rarity.RARE, "Ressources/PNG/NPC/Swordsman_lvl2", 64, 2.0f);
            case "Hibou Sagesse" ->
                new NPCData("Hibou Sagesse", 32, 32, Rarity.RARE, "Ressources/PNG/NPC/Owl", 64, 2.5f);
            default ->
                new NPCData("PNJ Inconnu", 32, 32, Rarity.COMMON, "Ressources/PNG/NPC/Default", 32, 1.5f);
        };
    }

    private static AnimationSet createAnimationsForNPC(String basePath, int size, float scale) {
        AnimationSet anim = new AnimationSet();
        try {
            anim.addDirectionalAnimation(EntityState.IDLE.toString(), basePath + "/Idle.png", size, size, 4, 4, 200);
            anim.addDirectionalAnimation(EntityState.WALKING.toString(), basePath + "/Walk.png", size, size, 4, 4, 160);
            anim.addDirectionalAnimation(EntityState.RUNNING.toString(), basePath + "/Run.png", size, size, 4, 4, 140);
            anim.addDirectionalAnimation(EntityState.HURT.toString(), basePath + "/Hurt.png", size, size, 4, 4, 100);
            anim.addDirectionalAnimation(EntityState.DYING.toString(), basePath + "/Death.png", size, size, 6, 4, 200);
            anim.setScale(scale);
        } catch (Exception e) {
            System.err.println("Erreur chargement animation NPC : " + e.getMessage());
        }
        return anim;
    }

    private static NPC applyDecorator(NPC npc, DecoratorConfig config) {
        return switch (config.type) {
            case DIALOGUE -> new DialogueNPCDecorator(npc, config.data);
            case QUEST_GIVER -> new QuestGiverNPCDecorator(npc, config.data);
        };
    }

    public static class DecoratorConfig {
        public DecoratorType type;
        public String data;
        public DecoratorConfig(DecoratorType type, String data) {
            this.type = type;
            this.data = data;
        }
    }
}
