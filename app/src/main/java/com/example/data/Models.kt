package com.example.data

// Domain Models

data class Hero(
    val name: String,
    val className: String,
    val strength: Int,
    val intelligence: Int,
    val agility: Int,
    val charisma: Int,
    val awakenedTraits: List<String>
)

data class InventoryItem(
    val id: String,
    val name: String,
    val type: String, // weapon, armor, consumable, quest, misc
    val description: String,
    val rarity: String // common, uncommon, rare, epic, legendary
)

data class Spell(
    val id: String,
    val name: String,
    val description: String,
    val color: String
)

data class Quest(
    val id: String,
    val name: String,
    val description: String,
    val objective: String,
    val isCompleted: Boolean,
    val rewardText: String
)

data class StoryChoice(
    val id: String,
    val text: String,
    val nextNodeId: String,
    val consequences: String? = null,
    val requiredStat: String? = null, // "strength", "intelligence", "agility", "charisma"
    val requiredStatValue: Int? = null,
    val rewardItem: InventoryItem? = null,
    val rewardSpell: Spell? = null
)

data class StoryNode(
    val id: String,
    val text: String,
    val choices: List<StoryChoice>,
    val isEnding: Boolean = false
)

// Repository class to abstract database operations and define story structure
class GameRepository(private val gameDao: GameDao) {

    // Streams of responsive UI states
    val characterFlow: kotlinx.coroutines.flow.Flow<CharacterEntity?> = gameDao.getCharacter()
    val inventoryFlow: kotlinx.coroutines.flow.Flow<List<InventoryEntity>> = gameDao.getInventory()
    val spellsFlow: kotlinx.coroutines.flow.Flow<List<SpellEntity>> = gameDao.getSpells()
    val gameScoresFlow: kotlinx.coroutines.flow.Flow<List<GameResultEntity>> = gameDao.getScores()
    val storyProgressFlow: kotlinx.coroutines.flow.Flow<StoryProgressEntity?> = gameDao.getProgress()
    val questsFlow: kotlinx.coroutines.flow.Flow<List<QuestEntity>> = gameDao.getQuests()

    suspend fun saveCharacter(name: String, className: String, str: Int, intel: Int, agi: Int, cha: Int, traits: List<String>) {
        gameDao.saveCharacter(
            CharacterEntity(
                name = name,
                className = className,
                strength = str,
                intelligence = intel,
                agility = agi,
                charisma = cha,
                awakenedTraits = traits.joinToString(",")
            )
        )
    }

    suspend fun deleteCharacter() {
        gameDao.deleteCharacter()
        gameDao.clearInventory()
        gameDao.clearSpells()
        gameDao.clearProgress()
        gameDao.clearQuests()
    }

    suspend fun saveQuest(quest: Quest) {
        gameDao.insertQuest(
            QuestEntity(
                id = quest.id,
                name = quest.name,
                description = quest.description,
                objective = quest.objective,
                isCompleted = quest.isCompleted,
                rewardText = quest.rewardText
            )
        )
    }

    suspend fun clearQuests() {
        gameDao.clearQuests()
    }

    suspend fun addInventoryItem(item: InventoryItem) {
        gameDao.insertInventoryItem(
            InventoryEntity(
                id = item.id,
                name = item.name,
                type = item.type,
                description = item.description,
                rarity = item.rarity
            )
        )
    }

    suspend fun addSpell(spell: Spell) {
        gameDao.insertSpell(
            SpellEntity(
                id = spell.id,
                name = spell.name,
                description = spell.description,
                color = spell.color
            )
        )
    }

    suspend fun saveScore(gameType: String, score: Int) {
        gameDao.saveGameResult(
            GameResultEntity(
                gameType = gameType,
                score = score
            )
        )
    }

    suspend fun saveStoryProgress(nodeId: String) {
        gameDao.saveProgress(StoryProgressEntity(currentNodeId = nodeId))
    }

    suspend fun resetProgress() {
        gameDao.clearProgress()
    }

    // Interactive branching story nodes definitions
    val storyNodes: Map<String, StoryNode> = mapOf(
        "start" to StoryNode(
            id = "start",
            text = "You awaken in a dimly lit crypt, the air thick with ancient whispers. Two passages lie before you. A heavy iron gate blocks the left corridor, while a faint, eerie glow beckons from the right.",
            choices = listOf(
                StoryChoice(
                    id = "c1",
                    text = "Force open the heavy iron gate",
                    nextNodeId = "left_gate",
                    requiredStat = "strength",
                    requiredStatValue = 6,
                    consequences = "Requires Strength (6+). You brace yourself against the cold iron."
                ),
                StoryChoice(
                    id = "c2",
                    text = "Take the glowing right corridor",
                    nextNodeId = "right_glow",
                    consequences = "You step cautiously toward the purple arcane light."
                )
            )
        ),
        "left_gate" to StoryNode(
            id = "left_gate",
            text = "With a mighty heave, you shatter the rusted iron lock! Beyond the gate lies an ancient, forgotten armory. Resting on a cracked stone pedestal is a pulsating obsidian blade.",
            choices = listOf(
                StoryChoice(
                    id = "c3",
                    text = "Claim the Blood-Forge Greatsword",
                    nextNodeId = "armory_claim",
                    rewardItem = InventoryItem(
                        id = "blood-sword",
                        name = "Blood-Forge Greatsword",
                        type = "weapon",
                        description = "A massive obsidian blade pulsing with dark crimson energy, bound directly to your soul.",
                        rarity = "epic"
                    ),
                    consequences = "You reach out and grasp the warm hilt."
                ),
                StoryChoice(
                    id = "c4",
                    text = "Search the dusty weapon chests",
                    nextNodeId = "armory_search",
                    requiredStat = "agility",
                    requiredStatValue = 5,
                    consequences = "Requires Agility (5+). You deftly check the surroundings for traps."
                )
            )
        ),
        "right_glow" to StoryNode(
            id = "right_glow",
            text = "The eerie glow leads you into a deep mystical library. Levitating in the center of the chamber is a swirling purple arcane vortex surrounding a thick, leather-bound grimoire.",
            choices = listOf(
                StoryChoice(
                    id = "c5",
                    text = "Decipher the glowing ancient runes",
                    nextNodeId = "library_decipher",
                    requiredStat = "intelligence",
                    requiredStatValue = 6,
                    consequences = "Requires Intelligence (6+). You focus your mind on the complex glyphs."
                ),
                StoryChoice(
                    id = "c6",
                    text = "Touch the raw swirling vortex directly",
                    nextNodeId = "library_vortex",
                    consequences = "You plunge your hand directly into the crackling raw purple energy."
                )
            )
        ),
        "armory_claim" to StoryNode(
            id = "armory_claim",
            text = "The Blood-Forge Greatsword binds violently to your soul! You feel immense dark energy pulsing through your veins, boosting your battle reflexes. Suddenly, a stone wall crumbles, revealing an exit leading out into the cold twilight hills.",
            choices = emptyList(),
            isEnding = true
        ),
        "armory_search" to StoryNode(
            id = "armory_search",
            text = "Your quick reflexes alert you just in time to dodge a hidden poison-dart trap! Deftly bypassing it, you pry open a reinforced chest and discover a legendary Obsidian Shield.",
            choices = listOf(
                StoryChoice(
                    id = "c7",
                    text = "Equip the Obsidian Shield and escape the crypt",
                    nextNodeId = "shield_escape",
                    rewardItem = InventoryItem(
                        id = "obsidian-shield",
                        name = "Obsidian Shield",
                        type = "armor",
                        description = "A sturdy shield forged from dark volcanic glass, completely impervious to low-tier magic.",
                        rarity = "legendary"
                    )
                )
            )
        ),
        "shield_escape" to StoryNode(
            id = "shield_escape",
            text = "With the legendary Obsidian Shield strapped tightly to your arm, you confidently stride through the exit, ready to face the terrors of the twilight realm as a master of defense.",
            choices = emptyList(),
            isEnding = true
        ),
        "library_decipher" to StoryNode(
            id = "library_decipher",
            text = "The shifting runes click into place in your mind! You decode the ancient, forbidden incantations and unlock the secrets of the Blood Flame spell.",
            choices = listOf(
                StoryChoice(
                    id = "c8",
                    text = "Inscribe the Blood Flame spell and exit",
                    nextNodeId = "spell_escape",
                    rewardSpell = Spell(
                        id = "blood-flame",
                        name = "Blood Flame",
                        description = "Ignite the air around you with columns of crackling dark crimson fire.",
                        color = "0xFFEF4444"
                    )
                )
            )
        ),
        "spell_escape" to StoryNode(
            id = "spell_escape",
            text = "With the dark crimson fire of Blood Flame dancing gracefully on your fingertips, you step boldly through the portal, ready to burn your enemies in the twilight wasteland.",
            choices = emptyList(),
            isEnding = true
        ),
        "library_vortex" to StoryNode(
            id = "library_vortex",
            text = "The vortex crackles and violently rejects your touch, but the magical backlash condenses a swirling orb of raw purple energy in your hand: a rare Void Essence.",
            choices = listOf(
                StoryChoice(
                    id = "c9",
                    text = "Store the Void Essence and flee the library",
                    nextNodeId = "vortex_escape",
                    rewardItem = InventoryItem(
                        id = "void-essence",
                        name = "Void Essence",
                        type = "consumable",
                        description = "A swirling purple droplet of raw magic. Using it completely restores arcane mana.",
                        rarity = "uncommon"
                    )
                )
            )
        ),
        "vortex_escape" to StoryNode(
            id = "vortex_escape",
            text = "Clutching the rare swirling void essence closely to your chest, you sprint through the library doors just as they collapse behind you, escaping out into the cold, silent twilight air.",
            choices = emptyList(),
            isEnding = true
        )
    )
}
