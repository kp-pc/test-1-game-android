package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class AppScreen {
    TITLE,
    CHARACTER_CREATOR,
    STORY,
    GAMES,
    GAME_MEMORY,
    GAME_TRIVIA,
    DASHBOARD
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val repository = GameRepository(database.gameDao())

    // Direct State flows mapping Room databases directly to simple model flows
    val characterState: StateFlow<Hero?> = repository.characterFlow
        .map { entity ->
            if (entity == null) null else Hero(
                name = entity.name,
                className = entity.className,
                strength = entity.strength,
                intelligence = entity.intelligence,
                agility = entity.agility,
                charisma = entity.charisma,
                awakenedTraits = if (entity.awakenedTraits.isEmpty()) emptyList() else entity.awakenedTraits.split(",")
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val inventoryState: StateFlow<List<InventoryItem>> = repository.inventoryFlow
        .map { list ->
            list.map {
                InventoryItem(it.id, it.name, it.type, it.description, it.rarity)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val spellsState: StateFlow<List<Spell>> = repository.spellsFlow
        .map { list ->
            list.map {
                Spell(it.id, it.name, it.description, it.color)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scoresState: StateFlow<List<GameResultEntity>> = repository.gameScoresFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentStoryNodeId: StateFlow<String> = repository.storyProgressFlow
        .map { it?.currentNodeId ?: "start" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "start")

    val questsState: StateFlow<List<Quest>> = repository.questsFlow
        .map { list ->
            list.map {
                Quest(it.id, it.name, it.description, it.objective, it.isCompleted, it.rewardText)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI State and Screen state
    private val _currentScreen = MutableStateFlow(AppScreen.TITLE)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    // Interactive message logs or toast handlers in ViewModel
    private val _uiMessage = MutableSharedFlow<String>()
    val uiMessage: SharedFlow<String> = _uiMessage.asSharedFlow()

    // Action Methods

    fun navigateTo(screen: AppScreen) {
        viewModelScope.launch {
            _currentScreen.value = screen
        }
    }

    fun makeCharacter(name: String, className: String, strength: Int, intelligence: Int, agility: Int, charisma: Int) {
        viewModelScope.launch {
            val traits = when (className) {
                "Shadowblade" -> listOf("Wraithstep", "Night-Sight", "Silent Strike")
                "Arcanist" -> listOf("Void-Siphoner", "Rune Reader", "Aura Sense")
                "Bloodknight" -> listOf("Sanguine Might", "Iron Will", "Frenzy Aura")
                else -> listOf("Wanderer's Heart")
            }
            repository.saveCharacter(name, className, strength, intelligence, agility, charisma, traits)
            
            // Populate initial questline
            repository.saveQuest(
                Quest(
                    id = "q_awakening",
                    name = "Shadowbound Awakening",
                    description = "You crawled back from the ashes of death in the deep chambers of Obsidian Crypt. Find your path.",
                    objective = "Resolve the dual corridors (Force open the Iron Gate OR step into the Glowing Passage).",
                    isCompleted = false,
                    rewardText = "Access to the twilight hills & starting equipment/spell"
                )
            )
            repository.saveQuest(
                Quest(
                    id = "q_trials",
                    name = "Arcane Games Champion",
                    description = "Prove your sharp memory and quick wit to the ancestors of the ashes.",
                    objective = "Successfully complete a Memory Match or Trivia game trial.",
                    isCompleted = false,
                    rewardText = "Unlocks the 'Elder Scholar' title and inner focus"
                )
            )

            _uiMessage.emit("Hero forged: $name the $className!")
            _currentScreen.value = AppScreen.STORY
        }
    }

    fun resetCharacter() {
        viewModelScope.launch {
            repository.deleteCharacter()
            repository.resetProgress()
            _uiMessage.emit("Current hero and campaign state have dissolved into ashes.")
            _currentScreen.value = AppScreen.TITLE
        }
    }

    fun exitGameToMenu() {
        _currentScreen.value = AppScreen.TITLE
    }

    fun chooseStoryChoice(choice: StoryChoice) {
        viewModelScope.launch {
            // Check stats
            val hero = characterState.value
            if (choice.requiredStat != null && choice.requiredStatValue != null) {
                if (hero == null) {
                    _uiMessage.emit("No hero forged to carry out this action!")
                    return@launch
                }
                val statVal = when (choice.requiredStat) {
                    "strength" -> hero.strength
                    "intelligence" -> hero.intelligence
                    "agility" -> hero.agility
                    "charisma" -> hero.charisma
                    else -> 0
                }
                if (statVal < choice.requiredStatValue) {
                    _uiMessage.emit("Stat check failed! Requires ${choice.requiredStat} of ${choice.requiredStatValue} (You have $statVal)")
                    return@launch
                } else {
                    _uiMessage.emit("Stat check PASSED: Your ${choice.requiredStat} ($statVal) carries you through!")
                }
            }

            // Grant rewards
            choice.rewardItem?.let {
                repository.addInventoryItem(it)
                _uiMessage.emit("Acquired: ${it.name} (${it.rarity})!")
            }
            choice.rewardSpell?.let {
                repository.addSpell(it)
                _uiMessage.emit("Learned spell: ${it.name}!")
            }

            if (choice.consequences != null) {
                _uiMessage.emit(choice.consequences)
            }

            // Quest update logic before saving the new progress node
            val currentNode = currentStoryNodeId.value
            val currentQuests = repository.questsFlow.first()
            if (currentNode == "start") {
                currentQuests.find { it.id == "q_awakening" }?.let { q ->
                    repository.saveQuest(
                        Quest(
                            id = q.id,
                            name = q.name,
                            description = q.description,
                            objective = q.objective,
                            isCompleted = true,
                            rewardText = q.rewardText
                        )
                    )
                    _uiMessage.emit("QUEST COMPLETED: 'Shadowbound Awakening'!")
                }

                if (choice.nextNodeId == "left_gate") {
                    repository.saveQuest(
                        Quest(
                            id = "q_armory",
                            name = "Spoils of the Armory",
                            description = "The heavy gate was shattered. A lost weapon forge awaits inside.",
                            objective = "Inquire the Crimson Greatsword or search dust chests.",
                            isCompleted = false,
                            rewardText = "Epochal volcanic gear"
                        )
                    )
                    _uiMessage.emit("NEW QUEST: 'Spoils of the Armory'!")
                } else if (choice.nextNodeId == "right_glow") {
                    repository.saveQuest(
                        Quest(
                            id = "q_library",
                            name = "Mysteries of the Grimoire",
                            description = "Follow the strange lilac glow to find a lost vault of runes.",
                            objective = "Decipher the ancient runes or brave the swirling void vortex.",
                            isCompleted = false,
                            rewardText = "Ancient sorcery runes and spellbooks"
                        )
                    )
                    _uiMessage.emit("NEW QUEST: 'Mysteries of the Grimoire'!")
                }
            } else if (currentNode == "left_gate") {
                currentQuests.find { it.id == "q_armory" }?.let { q ->
                    repository.saveQuest(
                        Quest(
                            id = q.id,
                            name = q.name,
                            description = q.description,
                            objective = q.objective,
                            isCompleted = true,
                            rewardText = q.rewardText
                        )
                    )
                    _uiMessage.emit("QUEST COMPLETED: 'Spoils of the Armory'!")
                }
            } else if (currentNode == "right_glow") {
                currentQuests.find { it.id == "q_library" }?.let { q ->
                    repository.saveQuest(
                        Quest(
                            id = q.id,
                            name = q.name,
                            description = q.description,
                            objective = q.objective,
                            isCompleted = true,
                            rewardText = q.rewardText
                        )
                    )
                    _uiMessage.emit("QUEST COMPLETED: 'Mysteries of the Grimoire'!")
                }
            }

            // Shift nodeId
            repository.saveStoryProgress(choice.nextNodeId)
        }
    }

    fun restartStory() {
        viewModelScope.launch {
            repository.resetProgress()
            // Reset story quests
            repository.saveQuest(
                Quest(
                    id = "q_awakening",
                    name = "Shadowbound Awakening",
                    description = "You crawled back from the ashes of death in the deep chambers of Obsidian Crypt. Find your path.",
                    objective = "Resolve the dual corridors (Force open the Iron Gate OR step into the Glowing Passage).",
                    isCompleted = false,
                    rewardText = "Access to the twilight hills & starting equipment/spell"
                )
            )
            // Retrieve other quests and set them to active/incomplete, or clear secondary ones
            try {
                val currentQuests = repository.questsFlow.first()
                currentQuests.forEach { q ->
                    if (q.id == "q_armory" || q.id == "q_library") {
                        repository.saveQuest(
                            Quest(
                                id = q.id,
                                name = q.name,
                                description = q.description,
                                objective = q.objective,
                                isCompleted = false,
                                rewardText = q.rewardText
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                // Safe check
            }
            _uiMessage.emit("Odyssey restarted from the dark crypt.")
        }
    }

    fun castSpell(spell: Spell) {
        viewModelScope.launch {
            _uiMessage.emit("You cast ${spell.name}! Purple sparks ignite...")
        }
    }

    fun saveMiniGameScore(gameType: String, score: Int) {
        viewModelScope.launch {
            repository.saveScore(gameType, score)
            _uiMessage.emit("$gameType score saved: $score pts!")

            // Complete the Arcane Games Champion quest
            val currentQuests = repository.questsFlow.first()
            currentQuests.find { it.id == "q_trials" }?.let { q ->
                if (!q.isCompleted) {
                    repository.saveQuest(
                        Quest(
                            id = q.id,
                            name = q.name,
                            description = q.description,
                            objective = q.objective,
                            isCompleted = true,
                            rewardText = q.rewardText
                        )
                    )
                    _uiMessage.emit("QUEST COMPLETED: 'Arcane Games Champion'!")
                }
            }
        }
    }

    // Retrieve active story node safely
    fun getStoryNode(nodeId: String): StoryNode {
        return repository.storyNodes[nodeId] ?: repository.storyNodes["start"]!!
    }
}
