#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <time.h>
int main(void) {
    const char *all_riddles[] = {
        "I turn once, what is out will not get in. I turn again, what is in will not get out. What am I?: Key.",
        "I have towns but no houses, lakes but no water, and mountains but no stone. What am I?: Map.",
        "I am always hungry, I must always be fed. The finger I touch will soon turn red. What am I?: Fire.",
        "I have seas without water, coasts without sand, towns without people, and mountains without rock. What am I?: Map.",
        "I speak without a mouth and hear without ears. I have no body, but I come alive with wind. What am I?: Echo.",
        "I am not alive, but I grow; I don’t have lungs, but I need air; I don’t have a mouth, but water kills me. What am I?: Fire.",
        "I can bring tears to your eyes; resurrect the dead, make you smile, and reverse time. I form in an instant but last a lifetime. What am I?: Memory.",
        "The more you take, the more you leave behind. What am I?: Footsteps.",
        "I have one eye, but cannot see. I am faster than any man alive, yet I never move. What am I?: Needle.",
        "I am two-faced, but bear one head. Men spill their blood for me. I have no legs but travel widely. I make kings immortal. What am I?: Coin.",
        "I can be cracked, made, told, and played. What am I?: Joke.",
        "I fly forever, rest never. What am I?: Wind.",
        "You measure my life in hours and I serve you by expiring. I’m quick when I’m thin and slow when I’m fat. The wind is my enemy. What am I?: Candle.",
        "I have a heart that doesn’t beat, a face that never smiles, and a mouth that never speaks. What am I?: Statue.",
        "I have keys but no locks. I have space but no room. You can enter, but you can’t go outside. What am I?: Keyboard.",
        "I can be long, or I can be short. I can be grown, or I can be bought. I can be painted or left bare. What am I?: Hair.",
        "I pass before the sun, yet make no shadow. What am I?: Wind.",
        "I have a head and a tail, but I’m not an animal. What am I?: Coin.",
        "I build up high but pull down low, I make mighty things fall, and with patience I grind stone to sand. What am I?: Time.",
        "I go around the world but always stay in a corner. What am I?: Stamp.",
        "I speak without words and often tell lies, I show you truth but sometimes disguise. I can make you younger or older in a single glance. What am I?: Mirror.",
        "I am the beginning of sorrow and the end of sickness. You cannot express me, yet I make words live. What am I?: S.",
        "I have lakes with no water, mountains with no stone, and cities with no people. What am I?: Map.",
        "I can fly without wings, I can cry without eyes. Wherever I go, darkness follows me. What am I?: Cloud.",
        "I begin the night and end the day, but I am neither night nor day. What am I?: N.",
        "I am always in front of you but can never be seen. What am I?: Future.",
        "I can be touched but never held; I can be given but not bought; I can be broken but still remain. What am I?: Promise.",
        "The more you have of me, the less you see. What am I?: Darkness.",
        "I speak in many tongues but never say a word; I carry history but never age. What am I?: Book.",
        "I run, yet I never walk. I have a mouth but never talk. What am I?: River.",
        "I start with an E, end with an E, and usually contain just one letter. What am I?: Envelope.",
        "The person who makes it doesn’t want it. The person who buys it doesn’t use it. The person who uses it never sees it. What is it?: Coffin.",
        "I build up castles, I tear down mountains, I make some men blind, I help others to see. What am I?: Sand.",
        "I have branches but no fruit, trunk, or leaves. What am I?: Bank.",
        "You can see me in water but never in the air. I disappear the moment you say my name. What am I?: Silence.",
        "I am sometimes white and sometimes dark; I have no shape but always cast one; I come and go with the sun. What am I?: Shadow.",
        "I'm lighter than what I'm made of and more of me is hidden than seen. What am I?: Iceberg.",
        "I creep up on you but never advance; I steal seconds but never minutes; I strengthen with sleep and weaken with stress. What am I?: Age.",
        "I am full of holes but still hold liquid. What am I?: Sponge.",
        "I am the beginning of the end, the end of time and space, the beginning of every end, and the end of every place. What am I?: E.",
        "What has keys but can’t open locks?: Piano.",
        "Which letter of the alphabet has the most water?: C.",
        "I'm an odd number. Take away one letter and I become even. What number am I?: Seven.",
        "If you have me, you want to share me. If you share me, you don’t have me. What am I?: Secret.",
        "Two in a corner, one in a room, zero in a house, but one in a shelter. What is it?: R.",
        "You see a boat filled with people — yet there isn’t a single person on board. How is that possible?: All the people are married.",
        "What gets wetter the more it dries?: Towel.",
        "If you multiply me by any other number, the answer will always be the same. What number am I?: Zero.",
        "What has a thumb and four fingers but isn’t alive?: Glove.",
        "What has many teeth but can’t bite?: Comb.",
        "What gets broken without being held?: Promise.",
        "What has legs but doesn’t walk?: Table.",
        "What has a neck but no head?: Bottle.",
        "What kind of tree can you carry in your hand?: Palm.",
        "What never asks a question but gets answered all the time?: Telephone.",
        "Which month has 28 days?: All of them.",
        "What has an eye but cannot see and can’t move?: Needle.",
        "What kind of band never plays music?: Rubber band.",
        "What’s orange and sounds like a parrot?: Carrot.",
        "What do you call an alligator in a vest?: Investigator.",
        "I sleep through the day and fly at night, but I have no feathers to aid my flight. What am I?: Bat.",
        "I am taken from a mine, locked up in a wooden case, and never released until I am used. What am I?: Pencil lead.",
        "I shave every day, but my beard stays the same. What am I?: Barber.",
        "I am tall when I’m young, and short when I’m old. What am I?: Candle.",
        "The more you take away from me, the bigger I get. What am I?: Hole.",
        "I go up but never come down. What am I?: Age.",
        "I'm found in the sky, in the sea, and in your eyes. What am I?: Blue.",
        "I'm full of stories but never speak. What am I?: Book.",
        "I start with a P, end with an E, and have thousands of letters. What am I?: Post office.",
        "I can’t be burned in fire or drowned in water. What am I?: Ice.",
        "I follow you all day long but disappear at night. What am I?: Shadow.",
        "I'm round as a dish, as deep as a cup, but all the king’s horses can’t pull me up. What am I?: Well.",
        "I have hands but no arms, a face but no eyes. What am I?: Clock.",
        "I am bought by the yard but worn by the foot. What am I?: Carpet.",
        "I'm seen in the water but never get wet. What am I?: Reflection.",
        "I have one head, one foot, and four legs. What am I?: Bed.",
        "I am a five-letter word, and I am feared by many. If you remove my first letter, I’m something you do every day. What am I?: Ghost.",
        "I'm always running but never move. What am I?: Time.",
        "I am a word of letters three; add two and fewer there will be. What am I?: Few.",
        "I can fly without wings and cry without eyes. What am I?: Cloud.",
        "I have 13 hearts but no other organs. What am I?: Deck of cards.",
        "I start with a T, end with a T, and have T in me. What am I?: Teapot.",
        "I move without legs, I roar without a mouth. What am I?: Thunder.",
        "I have four fingers and a thumb but am not alive. What am I?: Glove.",
        "You can hold me without touching me. What am I?: Breath.",
        "I can be caught but never thrown. What am I?: Cold.",
        "I'm always on the dinner table but never get eaten. What am I?: Plate.",
        "I'm found in socks, scarves, and mittens, and often in the paws of playful kittens. What am I?: Yarn.",
        "I'm where yesterday follows today, and tomorrow is in the middle. What am I?: Dictionary.",
        "I can be found once in a minute, twice in a moment, but never in a thousand years. What am I?: The letter M.",
        "I run but have no feet, I roar but have no mouth. What am I?: River.",
        "I hide but never sleep, I open but never close. What am I?: Eye.",
        "I'm a room with no doors or windows. What am I?: Mushroom.",
        "I am black when you buy me, red when you use me, and gray when you throw me away. What am I?: Charcoal.",
        "I go in hard, come out soft, and you blow me to make me hard again. What am I?: Bubble gum.",
        "I am so fragile that saying my name breaks me. What am I?: Silence.",
        "I can fill a room but take up no space. What am I?: Light.",
        "I have a neck but no head, two arms but no hands. What am I?: Shirt.",
        "I can travel the world while staying in a corner. What am I?: Stamp.",
        "I fall but never rise. What am I?: Rain.",
        "I am a box without hinges, key, or lid, yet golden treasure inside is hid. What am I?: Egg.",
        "I have roots that nobody sees, I am taller than trees. Up, up I go, but I never grow. What am I?: Mountain.",
        "I have a bed but never sleep, a mouth but never eat. What am I?: River.",
        "I am lighter than air, but a hundred people cannot lift me. What am I?: Bubble.",
        "I am an instrument you can hear but not touch or see. What am I?: Voice.",
        "I am something everyone can open, but no one can close. What am I?: Age.",
        "I am always in motion but never move myself. What am I?: Time.",
        "I can run but can’t walk, I can drip but can’t drop. What am I?: Water.",
        "I'm invisible, I weigh nothing, but you can still see me. What am I?: Reflection.",
        "I have an end but no beginning. What am I?: Death."
    };

    int total = sizeof(all_riddles) / sizeof(all_riddles[0]);

    /* Deduplicate riddles */
    char **unique = malloc(total * sizeof(char *));
    if (!unique) {
        fprintf(stderr, "Memory allocation failed\n");
        return 1;
    }

    int unique_count = 0;
    for (int i = 0; i < total; ++i) {
        int duplicate = 0;
        for (int j = 0; j < unique_count; ++j) {
            if (strcmp(all_riddles[i], unique[j]) == 0) {
                duplicate = 1;
                break;
            }
        }
        if (!duplicate) {
            unique[unique_count] = malloc(strlen(all_riddles[i]) + 1);
            strcpy(unique[unique_count], all_riddles[i]);
            unique_count++;
        }
    }

    /* Shuffle using Fisher–Yates */
    srand((unsigned int)time(NULL));
    for (int i = unique_count - 1; i > 0; --i) {
        int j = rand() % (i + 1);
        char *tmp = unique[i];
        unique[i] = unique[j];
        unique[j] = tmp;
    }

    /* Merge new riddles with riddles.txt */
    FILE *f = fopen("riddles.txt", "r");
    char existing[2000][512];
    int existing_count = 0;

    if (f) {
        while (fgets(existing[existing_count], sizeof(existing[0]), f)) {
            existing[existing_count][strcspn(existing[existing_count], "\n")] = 0;
            existing_count++;
        }
        fclose(f);
    }

    f = fopen("riddles.txt", "a");
    if (!f) {
        perror("fopen");
        for (int k = 0; k < unique_count; ++k) free(unique[k]);
        free(unique);
        return 1;
    }

    int added = 0;
    for (int i = 0; i < unique_count; ++i) {
        int found = 0;
        for (int j = 0; j < existing_count; ++j) {
            if (strcmp(unique[i], existing[j]) == 0) {
                found = 1;
                break;
            }
        }
        if (!found) {
            fprintf(f, "%s\n", unique[i]);
            added++;
        }
    }

    fclose(f);

    printf("✅ %d new riddles added to riddles.txt.\n", added);
    printf("✅ %d unique riddles processed (shuffled).\n", unique_count);

    for (int k = 0; k < unique_count; ++k) free(unique[k]);
    free(unique);

    return 0;
}