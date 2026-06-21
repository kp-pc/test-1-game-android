package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.*
import kotlin.random.Random

// Beautiful, unified custom colors for Shadowbound (Immersive UI Theme)
object ShadowColors {
    val DeepVoid = Color(0xFF0A0A0A)
    val DarkObsidian = Color(0xFF141414)
    val CardBackground = Color(0xFF1C1C1C)
    val MagicPurple = Color(0xFFFF5722) // Blazing Orange Primary Accent
    val LightPurple = Color(0xFFFF8D6E) // Soft Coral/Orange Light Accent
    val BloodRed = Color(0xFFE64A19)    // Fiery Deep Red-Orange
    val SoftCoral = Color(0xFFFF5722)   // Blazing Orange Secondary Accent
    val SparkGold = Color(0xFFFFB74D)   // Sunset Gold
    val EpicPurple = Color(0xFFFF7043)  // Warm Orange Accent
    val LegendaryGold = Color(0xFFFF5722)
    val GrassGreen = Color(0xFF10B981)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WelcomeScreen(
    viewModel: GameViewModel,
    modifier: Modifier = Modifier
) {
    val character by viewModel.characterState.collectAsState()
    
    // Ambient rising ashes/glow effect using Canvas animation
    val infiniteTransition = rememberInfiniteTransition(label = "ambient")
    val ambientOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ambient_offset"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ShadowColors.DeepVoid)
            .drawBehind {
                // Base vertical gradient from bottom-[#1A110D] to top-[#2C2C2C]
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Color(0xFF2C2C2C), Color(0xFF1A110D))
                    )
                )
                // Top-centered circular glow radial gradient: orange (FF5722) with 0.15 opacity fading to transparent
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFF5722).copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(size.width / 2f, 0f),
                        radius = size.width * 1.2f
                    )
                )
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
                .safeDrawingPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(40.dp))
            
            // Gothic Crest Emblem (drawn programmatically using shapes)
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .clip(CircleShape)
                    .background(Brush.sweepGradient(listOf(ShadowColors.MagicPurple, ShadowColors.BloodRed, ShadowColors.MagicPurple)))
                    .padding(3.dp)
                    .clip(CircleShape)
                    .background(ShadowColors.DarkObsidian),
                contentAlignment = Alignment.Center
            ) {
                // Using standard cross icon for gothic crest
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Shadowbound Crest",
                    tint = ShadowColors.BloodRed,
                    modifier = Modifier.size(54.dp)
                )
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Arcane Sparkle",
                    tint = ShadowColors.SparkGold,
                    modifier = Modifier
                        .size(24.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = (-12).dp, y = (12).dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Main Headings styled with Gothic / Display weight
            Text(
                text = "SHADOWBOUND",
                fontSize = 38.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 6.sp,
                color = Color.White,
                fontFamily = FontFamily.Serif,
                textAlign = TextAlign.Center
            )

            Text(
                text = "AGE OF ASHES",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                color = ShadowColors.LightPurple,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Forge your destiny in a choice-driven fantasy text-RPG. Create an awakened custom hero, pass attribute trials, unlock ancient spells, and play arcane mini-games.",
                fontSize = 13.sp,
                color = Color.LightGray,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Unified Button Layout
            Column(
                modifier = Modifier.widthIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // CONTINUE ODYSSEY button
                Button(
                    onClick = { viewModel.navigateTo(AppScreen.STORY) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("continue_odyssey_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (character == null) Color.DarkGray else ShadowColors.MagicPurple,
                        contentColor = if (character == null) Color.LightGray else Color.Black
                    ),
                    shape = RoundedCornerShape(16.dp),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
                ) {
                    val label = if (character == null) "Initiate Odyssey (Forge First)" else "Continue Odyssey"
                    Text(
                        text = label.uppercase(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = 1.sp
                    )
                }

                // FORGE NEW HERO button
                OutlinedButton(
                    onClick = { viewModel.navigateTo(AppScreen.CHARACTER_CREATOR) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("forge_hero_btn"),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = ShadowColors.SoftCoral
                    ),
                    border = BorderStroke(1.5.dp, ShadowColors.SoftCoral.copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = (if (character == null) "Forge New Hero" else "Forge Another Hero").uppercase(),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontFamily = FontFamily.Serif,
                        letterSpacing = 1.sp
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // ARCANE TRIALS
                    Button(
                        onClick = { viewModel.navigateTo(AppScreen.GAMES) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("arcane_trials_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ShadowColors.CardBackground,
                            contentColor = Color.White
                        ),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "Arcane Games", tint = ShadowColors.SparkGold, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Trials", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }

                    // SOUL DASHBOARD
                    Button(
                        onClick = { viewModel.navigateTo(AppScreen.DASHBOARD) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("soul_dashboard_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ShadowColors.CardBackground,
                            contentColor = Color.White
                        ),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Default.Person, contentDescription = "Dashboard", tint = ShadowColors.SoftCoral, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Soul", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun CharacterCreatorScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("") }
    var selectedClass by remember { mutableStateOf("Shadowblade") }
    
    // Core attributes states
    var strValue by remember { mutableIntStateOf(5) }
    var intValue by remember { mutableIntStateOf(5) }
    var agiValue by remember { mutableIntStateOf(5) }
    var chaValue by remember { mutableIntStateOf(5) }

    // Rolling multiplier effect which makes it incredibly fun!
    var isRolling by remember { mutableStateOf(false) }

    // Helper functions for class descriptors
    val classDesc = when (selectedClass) {
        "Shadowblade" -> "Silent master of shadows and illusions. High Agility and Magic capabilities. Starting traits: Wraithstep, Night-Sight, Silent Strike."
        "Arcanist" -> "Wielder of forbidden raw cosmic portal energy. Exceptional Intelligence and Charisma. Starting traits: Void-Siphoner, Rune Reader, Aura Sense."
        "Bloodknight" -> "Fierce combat veteran, uses crimson energy to bolster strikes. High Strength and Stamina. Starting traits: Sanguine Might, Iron Will, Frenzy Aura."
        else -> ""
    }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Forge Hero Soul", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Return to Hub")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ShadowColors.DarkObsidian,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = ShadowColors.DeepVoid,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ShadowColors.DeepVoid)
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Introductory Card
            Card(
                colors = CardDefaults.cardColors(containerColor = ShadowColors.CardBackground),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Forging a Hero's Vessel",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Serif
                    )
                    Text(
                        text = "Whisper a name, select an awakened Class, and roll high attribute levels to prepare for the crypt's checks and blockades.",
                        fontSize = 12.sp,
                        color = Color.LightGray,
                        modifier = Modifier.padding(top = 4.dp),
                        lineHeight = 18.sp
                    )
                }
            }

            // Input Name
            OutlinedTextField(
                value = name,
                onValueChange = { if (it.length <= 16) name = it },
                label = { Text("Vessel Name", color = Color.Gray) },
                singleLine = true,
                maxLines = 1,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = ShadowColors.MagicPurple,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.15f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("hero_name_input"),
                placeholder = { Text("E.g., Alistair", color = Color.DarkGray) }
            )

            // Dynamic Class Custom Selection Grid
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Select Awakened Class",
                    fontWeight = FontWeight.SemiBold,
                    color = ShadowColors.LightPurple,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Shadowblade", "Arcanist", "Bloodknight").forEach { mClass ->
                        val isSel = selectedClass == mClass
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(if (isSel) ShadowColors.MagicPurple else ShadowColors.CardBackground)
                                .border(
                                    1.5.dp,
                                    if (isSel) ShadowColors.SoftCoral else Color.White.copy(alpha = 0.05f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    selectedClass = mClass
                                    // Give a smart preset adjust
                                    when (mClass) {
                                        "Shadowblade" -> {
                                            strValue = 5; intValue = 6; agiValue = 7; chaValue = 4
                                        }
                                        "Arcanist" -> {
                                            strValue = 4; intValue = 8; agiValue = 5; chaValue = 6
                                        }
                                        "Bloodknight" -> {
                                            strValue = 8; intValue = 4; agiValue = 5; chaValue = 5
                                        }
                                    }
                                }
                                .padding(vertical = 12.dp)
                                .testTag("class_${mClass.lowercase()}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = mClass,
                                color = if (isSel) Color.Black else Color.Gray,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                fontFamily = FontFamily.Serif
                            )
                        }
                    }
                }

                // Class Description block
                Text(
                    text = classDesc,
                    fontSize = 11.sp,
                    fontStyle = FontStyle.Italic,
                    color = Color.LightGray,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White.copy(0.02f), RoundedCornerShape(8.dp))
                        .padding(10.dp),
                    lineHeight = 16.sp
                )
            }

            // Interactive Rolling Box
            Card(
                colors = CardDefaults.cardColors(containerColor = ShadowColors.CardBackground),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Core Attributes (1d6 + 5 Base)",
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace
                        )

                        IconButton(
                            onClick = {
                                isRolling = true
                            },
                            modifier = Modifier
                                .background(ShadowColors.BloodRed, CircleShape)
                                .size(36.dp)
                                .testTag("reroll_stats_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Roll attributes values",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Attribute rolling handler
                    LaunchedEffect(isRolling) {
                        if (isRolling) {
                            repeat(6) {
                                strValue = Random.nextInt(1, 7) + 5
                                intValue = Random.nextInt(1, 7) + 5
                                agiValue = Random.nextInt(1, 7) + 5
                                chaValue = Random.nextInt(1, 7) + 5
                                delay(80)
                            }
                            isRolling = false
                        }
                    }

                    // Display Stat bars
                    listOf(
                        "Strength 💪" to strValue,
                        "Intelligence 🔮" to intValue,
                        "Agility ⚡" to agiValue,
                        "Charisma 🔥" to chaValue
                    ).forEach { (label, value) ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = label,
                                color = Color.White,
                                fontSize = 12.sp,
                                modifier = Modifier.width(110.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            LineProgress(
                                value = value,
                                max = 12,
                                color = if (value >= 8) ShadowColors.SparkGold else ShadowColors.MagicPurple,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = value.toString(),
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Forge Soul Finish action
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        viewModel.makeCharacter(
                            name = name.trim(),
                            className = selectedClass,
                            strength = strValue,
                            intelligence = intValue,
                            agility = agiValue,
                            charisma = chaValue
                        )
                    }
                },
                enabled = name.isNotBlank() && !isRolling,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("forge_soul_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ShadowColors.MagicPurple,
                    disabledContainerColor = Color.DarkGray,
                    contentColor = Color.Black,
                    disabledContentColor = Color.Gray
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "FORGE HERO SOUL",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    fontFamily = FontFamily.Serif
                )
            }
        }
    }
}

@Composable
fun LineProgress(
    value: Int,
    max: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val progress = (value.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .height(8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(Color.DarkGray)
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(progress)
                .background(color)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StoryScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val character by viewModel.characterState.collectAsState()
    val inventory by viewModel.inventoryState.collectAsState()
    val spells by viewModel.spellsState.collectAsState()
    val currentNodeId by viewModel.currentStoryNodeId.collectAsState()
    val quests by viewModel.questsState.collectAsState()

    val node = viewModel.getStoryNode(currentNodeId)
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Profile, 1 = Inventory, 2 = Spells
    var showQuestJournal by remember { mutableStateOf(false) }

    if (showQuestJournal) {
        QuestJournalDialog(quests = quests, onDismiss = { showQuestJournal = false })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shadowbound Odyssey", fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Return to Hub")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showQuestJournal = true },
                        modifier = Modifier.testTag("top_bar_quest_log_btn")
                    ) {
                        val activeCount = quests.count { !it.isCompleted }
                        if (activeCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = ShadowColors.BloodRed,
                                        contentColor = Color.White
                                    ) {
                                        Text("$activeCount")
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Star, contentDescription = "Quest Journal", tint = Color.White)
                            }
                        } else {
                            Icon(Icons.Default.Star, contentDescription = "Quest Journal", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ShadowColors.DarkObsidian,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = ShadowColors.DeepVoid,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ShadowColors.DeepVoid)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // STORY BOARD COMPONENT (Scrollable stories & choices)
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, ShadowColors.MagicPurple.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1.3f)
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF2C2C2C), Color(0xFF1A110D))
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "SHADOWBOUND TALE",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = ShadowColors.SoftCoral,
                            letterSpacing = 1.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    item {
                        // Node Text with nice gothic spacing
                        Text(
                            text = node.text,
                            fontSize = 15.sp,
                            color = Color.White,
                            lineHeight = 24.sp,
                            fontFamily = FontFamily.Serif
                        )
                    }

                    if (node.isEnding) {
                        item {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ShadowColors.LegendaryGold.copy(0.1f), RoundedCornerShape(8.dp))
                                    .border(1.dp, ShadowColors.LegendaryGold.copy(0.4f), RoundedCornerShape(8.dp))
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = "Concluded", tint = ShadowColors.LegendaryGold, modifier = Modifier.size(36.dp))
                                Text("The Tale Concludes", fontWeight = FontWeight.Bold, color = ShadowColors.LegendaryGold, fontSize = 15.sp)
                                Text("Your decisions have forged an ending. You can restart the odyssey anytime to test other paths and attributes.", fontSize = 12.sp, color = Color.LightGray, textAlign = TextAlign.Center)
                                
                                Button(
                                    onClick = { viewModel.restartStory() },
                                    colors = ButtonDefaults.buttonColors(containerColor = ShadowColors.LegendaryGold),
                                    modifier = Modifier.padding(top = 8.dp).testTag("restart_odyssey_btn")
                                ) {
                                    Text("Restart Odyssey", fontWeight = FontWeight.Bold, color = Color.Black)
                                }
                            }
                        }
                    } else {
                        // Options Listing
                        items(node.choices) { choice ->
                            val hasCheck = choice.requiredStat != null && choice.requiredStatValue != null
                            val satisfies = if (!hasCheck) true else {
                                val currentVal = when (choice.requiredStat) {
                                    "strength" -> character?.strength ?: 0
                                    "intelligence" -> character?.intelligence ?: 0
                                    "agility" -> character?.agility ?: 0
                                    "charisma" -> character?.charisma ?: 0
                                    else -> 0
                                }
                                currentVal >= (choice.requiredStatValue ?: 0)
                            }

                            Button(
                                onClick = { viewModel.chooseStoryChoice(choice) },
                                enabled = satisfies,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (satisfies) ShadowColors.DarkObsidian else Color.White.copy(0.02f),
                                    disabledContainerColor = Color.White.copy(0.02f),
                                    contentColor = Color.White,
                                    disabledContentColor = Color.DarkGray
                                ),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (satisfies) ShadowColors.MagicPurple.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.05f)
                                ),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("choice_${choice.id}"),
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = choice.text,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            fontFamily = FontFamily.Serif,
                                            color = if (satisfies) Color.White else Color.Gray,
                                            modifier = Modifier.weight(1f)
                                        )

                                        if (hasCheck) {
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(
                                                        if (satisfies) ShadowColors.GrassGreen.copy(0.15f)
                                                        else ShadowColors.BloodRed.copy(0.15f)
                                                    )
                                                    .padding(horizontal = 6.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = "${choice.requiredStat?.uppercase()} ${choice.requiredStatValue}+",
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (satisfies) ShadowColors.GrassGreen else ShadowColors.BloodRed
                                                )
                                            }
                                        }
                                    }

                                    if (choice.consequences != null) {
                                        Text(
                                            text = choice.consequences,
                                            fontSize = 11.sp,
                                            fontStyle = FontStyle.Italic,
                                            color = Color.Gray
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // RPG COMPANION PANEL (Bottom panel for stats/inventory/spells)
            Card(
                colors = CardDefaults.cardColors(containerColor = ShadowColors.CardBackground),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Header Tabs
                    TabRow(
                        selectedTabIndex = activeTab,
                        containerColor = ShadowColors.DarkObsidian,
                        contentColor = ShadowColors.MagicPurple
                    ) {
                        Tab(
                            selected = activeTab == 0,
                            onClick = { activeTab = 0 },
                            text = { Text("Profile", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Hero", modifier = Modifier.size(14.dp)) }
                        )
                        Tab(
                            selected = activeTab == 1,
                            onClick = { activeTab = 1 },
                            text = { Text("Items (${inventory.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            icon = { Icon(Icons.Default.List, contentDescription = "Backpack", modifier = Modifier.size(14.dp)) }
                        )
                        Tab(
                            selected = activeTab == 2,
                            onClick = { activeTab = 2 },
                            text = { Text("Spells (${spells.size})", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Magic", modifier = Modifier.size(14.dp)) }
                        )
                        Tab(
                            selected = activeTab == 3,
                            onClick = { activeTab = 3 },
                            text = { Text("Quests (${quests.count { !it.isCompleted }})", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            icon = { Icon(Icons.Default.Star, contentDescription = "Journal", modifier = Modifier.size(14.dp)) }
                        )
                    }

                    // Content based on tab
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    ) {
                        when (activeTab) {
                            0 -> {
                                if (character == null) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("No hero has been forged yet.", color = Color.Gray, fontSize = 12.sp)
                                            Button(
                                                onClick = { viewModel.navigateTo(AppScreen.CHARACTER_CREATOR) },
                                                colors = ButtonDefaults.buttonColors(containerColor = ShadowColors.SoftCoral)
                                            ) {
                                                Text("Forge Hero Soul", color = Color.White)
                                            }
                                        }
                                    }
                                } else {
                                    val char = character!!
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(char.name, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp, fontFamily = FontFamily.Serif)
                                                Text("CLASS: ${char.className.uppercase()}", fontSize = 10.sp, color = ShadowColors.LightPurple, fontWeight = FontWeight.Bold)
                                            }
                                            
                                            Button(
                                                onClick = { viewModel.resetCharacter() },
                                                colors = ButtonDefaults.buttonColors(containerColor = ShadowColors.BloodRed.copy(0.15f), contentColor = ShadowColors.BloodRed),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                                modifier = Modifier.height(32.dp)
                                            ) {
                                                Text("Discard Soul", fontSize = 10.sp)
                                            }
                                        }

                                        Divider(color = Color.DarkGray.copy(0.5f))

                                        // Core stats Grid
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf(
                                                "STR" to char.strength,
                                                "INT" to char.intelligence,
                                                "AGI" to char.agility,
                                                "CHA" to char.charisma
                                            ).forEach { (lbl, valStr) ->
                                                Card(
                                                    colors = CardDefaults.cardColors(containerColor = ShadowColors.DarkObsidian),
                                                    border = BorderStroke(1.dp, Color.DarkGray.copy(0.5f)),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Column(
                                                        modifier = Modifier.padding(6.dp),
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Text(lbl, fontSize = 9.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                                                        Text(valStr.toString(), fontSize = 14.sp, color = Color.White, fontWeight = FontWeight.Black)
                                                    }
                                                }
                                            }
                                        }

                                        // Traits sliding view
                                        Text("Awakened Traits", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ShadowColors.LightPurple, modifier = Modifier.padding(top = 4.dp))
                                        Row(
                                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            char.awakenedTraits.forEach { trait ->
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(ShadowColors.MagicPurple.copy(0.15f))
                                                        .border(1.dp, ShadowColors.MagicPurple.copy(0.3f), RoundedCornerShape(6.dp))
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Text(trait, fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            1 -> {
                                if (inventory.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Default.Star, contentDescription = "Empty Bag", tint = Color.Gray, modifier = Modifier.size(24.dp))
                                            Text("Inventory is currently empty.", color = Color.Gray, fontSize = 12.sp)
                                            Text("Discover choices pointing to weapon claims or secret chests.", fontSize = 10.sp, color = Color.DarkGray, textAlign = TextAlign.Center)
                                        }
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(inventory) { item ->
                                            val rarityColor = when(item.rarity.lowercase()) {
                                                "epic" -> ShadowColors.EpicPurple
                                                "legendary" -> ShadowColors.LegendaryGold
                                                "uncommon" -> ShadowColors.LightPurple
                                                else -> Color.Gray
                                            }
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = ShadowColors.DarkObsidian),
                                                border = BorderStroke(1.dp, rarityColor.copy(0.4f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(36.dp)
                                                            .clip(CircleShape)
                                                            .background(rarityColor.copy(0.15f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.Star,
                                                            contentDescription = item.type,
                                                            tint = rarityColor,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                    
                                                    Spacer(modifier = Modifier.width(10.dp))
                                                    
                                                    Column {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Text(item.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                            Spacer(modifier = Modifier.width(6.dp))
                                                            Text(
                                                                text = item.rarity.uppercase(),
                                                                color = rarityColor,
                                                                fontSize = 9.sp,
                                                                fontWeight = FontWeight.Bold
                                                            )
                                                        }
                                                        Text(item.description, color = Color.LightGray, fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp))
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            2 -> {
                                if (spells.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Default.Star, contentDescription = "Empty Spells", tint = Color.Gray, modifier = Modifier.size(24.dp))
                                            Text("No magical runes memorized yet.", color = Color.Gray, fontSize = 12.sp)
                                            Text("Decipher ancient chambers to add secret spells.", fontSize = 10.sp, color = Color.DarkGray, textAlign = TextAlign.Center)
                                        }
                                    }
                                } else {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        items(spells) { spell ->
                                            Card(
                                                colors = CardDefaults.cardColors(containerColor = ShadowColors.DarkObsidian),
                                                border = BorderStroke(1.dp, ShadowColors.MagicPurple.copy(0.4f)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    IconButton(
                                                        onClick = { viewModel.castSpell(spell) },
                                                        modifier = Modifier
                                                            .background(Color(0xFFFF3366).copy(0.1f), CircleShape)
                                                            .size(40.dp)
                                                    ) {
                                                        Icon(Icons.Default.PlayArrow, contentDescription = "Cast ${spell.name}", tint = ShadowColors.BloodRed)
                                                    }

                                                    Spacer(modifier = Modifier.width(10.dp))

                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(spell.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                                        Text(spell.description, color = Color.LightGray, fontSize = 11.sp, lineHeight = 15.sp, modifier = Modifier.padding(top = 2.dp))
                                                    }

                                                    Button(
                                                        onClick = { viewModel.castSpell(spell) },
                                                        colors = ButtonDefaults.buttonColors(containerColor = ShadowColors.MagicPurple),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                                        modifier = Modifier.height(28.dp)
                                                    ) {
                                                        Text("Cast", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            3 -> {
                                QuestLogContent(quests = quests)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ARCANE TRIALS GAMES HUB
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GamesScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scores by viewModel.scoresState.collectAsState()

    // Filter best score
    val memoryBest = scores.filter { it.gameType == "Memory" }.maxOfOrNull { it.score } ?: 0
    val triviaBest = scores.filter { it.gameType == "Trivia" }.maxOfOrNull { it.score } ?: 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Arcane Trials Hub", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Return to Hub")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ShadowColors.DarkObsidian,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = ShadowColors.DeepVoid,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ShadowColors.DeepVoid)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "TEST THE HERO'S MIND",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ShadowColors.SoftCoral,
                letterSpacing = 2.sp,
                fontFamily = FontFamily.Monospace
            )

            // Memory Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, ShadowColors.MagicPurple.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF2C2C2C), Color(0xFF1A110D))
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Trial of Memory", fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = Color.White)
                        Icon(Icons.Default.List, contentDescription = "Grid memory matching", tint = ShadowColors.LightPurple)
                    }
                    Text("Deftly trace matches across ancient concealed ruins. Each clean match adds +15 score. Memory failures cause runes to disappear again.", fontSize = 12.sp, color = Color.LightGray, lineHeight = 18.sp)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Best trial outcome: $memoryBest pts", color = ShadowColors.SparkGold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Button(
                            onClick = { viewModel.navigateTo(AppScreen.GAME_MEMORY) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ShadowColors.MagicPurple,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("start_memory_btn")
                        ) {
                            Text("Begin Trial", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }

            // Trivia Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, ShadowColors.BloodRed.copy(alpha = 0.25f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF2C2C2C), Color(0xFF1A110D))
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Trial of Void Wisdom", fontSize = 18.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = Color.White)
                        Icon(Icons.Default.Star, contentDescription = "Wisdom test trivia", tint = ShadowColors.SoftCoral)
                    }
                    Text("Resolve difficult questions testing your understanding of forbidden history, space entities, and dark magic schools in the void.", fontSize = 12.sp, color = Color.LightGray, lineHeight = 18.sp)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Best trial outcome: $triviaBest pts", color = ShadowColors.SparkGold, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Button(
                            onClick = { viewModel.navigateTo(AppScreen.GAME_TRIVIA) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ShadowColors.MagicPurple,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.testTag("start_trivia_btn")
                        ) {
                            Text("Begin Trial", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }
    }
}

// 1. TRIAL OF MEMORY GAME
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun MemoryMatchGame(
    viewModel: GameViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val RUNES = listOf("🔮", "🌟", "🛡️", "🕯️", "🕸️", "💀", "⚰️", "🌀")
    
    // Shuffler
    val cards = remember {
        mutableStateListOf<String>().apply {
            addAll((RUNES + RUNES).shuffled())
        }
    }

    val flipped = remember { mutableStateMapOf<Int, Boolean>() }
    val matched = remember { mutableStateMapOf<Int, Boolean>() }
    val selectedIndices = remember { mutableStateListOf<Int>() }

    var score by remember { mutableIntStateOf(0) }
    var gameOver by remember { mutableStateOf(false) }

    // Click handler with safely guarded lock
    val handleFlip: (Int) -> Unit = { idx ->
        if (!gameOver && !matched.containsKey(idx) && !flipped.containsKey(idx) && selectedIndices.size < 2) {
            flipped[idx] = true
            selectedIndices.add(idx)

            if (selectedIndices.size == 2) {
                val first = selectedIndices[0]
                val second = selectedIndices[1]
                if (cards[first] == cards[second]) {
                    score += 15
                    matched[first] = true
                    matched[second] = true
                    selectedIndices.clear()

                    if (matched.size == cards.size) {
                        gameOver = true
                        viewModel.saveMiniGameScore("Memory", score)
                    }
                } else {
                    // Turn over after short delay
                    selectedIndices.clear()
                }
            }
        }
    }

    // Coroutine helper for flipped delays
    if (selectedIndices.isEmpty() && flipped.size > matched.size) {
        LaunchedEffect(flipped.size) {
            delay(1000)
            // Clear any non-matched index from flipped maps
            val toRemove = flipped.keys.filter { !matched.containsKey(it) }
            toRemove.forEach { flipped.remove(it) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trial of Memory", fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Return to Trials")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ShadowColors.DarkObsidian)
            )
        },
        containerColor = ShadowColors.DeepVoid,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ShadowColors.DeepVoid)
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Match Ancient Runes", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("Score: $score pts", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }

            if (gameOver) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ShadowColors.CardBackground),
                    border = BorderStroke(2.dp, ShadowColors.SparkGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = "Completed Match", tint = ShadowColors.SparkGold, modifier = Modifier.size(48.dp))
                        Text("Trial Concluded", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White, fontFamily = FontFamily.Serif)
                        Text("You matched all concealed runes elegantly! Your mind remains aligned with the void.", fontSize = 12.sp, color = Color.LightGray, textAlign = TextAlign.Center)
                        Text("FINAL SCORE: $score PTS", fontSize = 18.sp, fontWeight = FontWeight.Black, color = ShadowColors.SparkGold)
                        
                        Button(
                            onClick = {
                                // Reset
                                cards.clear()
                                cards.addAll((RUNES + RUNES).shuffled())
                                flipped.clear()
                                matched.clear()
                                selectedIndices.clear()
                                score = 0
                                gameOver = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ShadowColors.MagicPurple),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Replay Trial", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // Display Card Grid (4x4 layout)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (row in 0 until 4) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (col in 0 until 4) {
                                val idx = row * 4 + col
                                val isFlipped = flipped.containsKey(idx) || matched.containsKey(idx)
                                val isMatched = matched.containsKey(idx)
                                
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isMatched) ShadowColors.GrassGreen.copy(0.15f)
                                            else if (isFlipped) ShadowColors.CardBackground
                                            else ShadowColors.DarkObsidian
                                        )
                                        .border(
                                            1.dp,
                                            if (isMatched) ShadowColors.GrassGreen
                                            else if (isFlipped) ShadowColors.MagicPurple
                                            else Color.DarkGray
                                        )
                                        .clickable { handleFlip(idx) }
                                        .testTag("memory_tile_$idx"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isFlipped) {
                                        Text(cards[idx], fontSize = 24.sp)
                                    } else {
                                        Text("?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.DarkGray)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 2. TRIAL OF WISDOM TRIVIA
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun TriviaGame(
    viewModel: GameViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val questions = remember {
        listOf(
            StoryNode(
                id = "q1",
                text = "Which forbidden school of magic manipulates the life force of others?",
                choices = listOf(
                    StoryChoice("o1_1", "Necromancy", "next", consequences = ""),
                    StoryChoice("o1_2", "Pyromancy", "", consequences = ""),
                    StoryChoice("o1_3", "Chronology", "", consequences = ""),
                    StoryChoice("o1_4", "Illusion", "", consequences = "")
                )
            ),
            StoryNode(
                id = "q2",
                text = "What celestial event weakens the barrier between the mortal realm and the void?",
                choices = listOf(
                    StoryChoice("o2_1", "Solar Eclipse", "", consequences = ""),
                    StoryChoice("o2_2", "Blood Moon", "next", consequences = ""),
                    StoryChoice("o2_3", "Meteor Shower", "", consequences = ""),
                    StoryChoice("o2_4", "Vernal Equinox", "", consequences = "")
                )
            ),
            StoryNode(
                id = "q3",
                text = "Which ancient artifact is said to contain the soul of the first Shadow King?",
                choices = listOf(
                    StoryChoice("o3_1", "The Obsidian Crown", "next", consequences = ""),
                    StoryChoice("o3_2", "The Void Sceptre", "", consequences = ""),
                    StoryChoice("o3_3", "The Bloodstone Ring", "", consequences = ""),
                    StoryChoice("o3_4", "The Shadow Grimoire", "", consequences = "")
                )
            )
        )
    }

    var currentQIdx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selectedAns by remember { mutableStateOf<String?>(null) }
    var gameOver by remember { mutableStateOf(false) }

    val currentQ = questions[currentQIdx]
    val correctAnswerString = when(currentQIdx) {
        0 -> "Necromancy"
        1 -> "Blood Moon"
        2 -> "The Obsidian Crown"
        else -> ""
    }

    val handleAnswer: (String) -> Unit = { selected ->
        if (selectedAns == null) {
            selectedAns = selected
            if (selected == correctAnswerString) {
                score += 10
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Trial of Void Wisdom", fontFamily = FontFamily.Serif) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Return to Trials")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = ShadowColors.DarkObsidian)
            )
        },
        containerColor = ShadowColors.DeepVoid,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ShadowColors.DeepVoid)
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            if (gameOver) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ShadowColors.CardBackground),
                    border = BorderStroke(2.dp, ShadowColors.SparkGold),
                    modifier = Modifier.fillMaxWidth().padding(top = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = "Completed Trivia", tint = ShadowColors.SparkGold, modifier = Modifier.size(48.dp))
                        Text("Trivia Terminated", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.White, fontFamily = FontFamily.Serif)
                        Text("You solved the void's ancient trials of knowledge! Your high scores are recorded.", fontSize = 12.sp, color = Color.LightGray, textAlign = TextAlign.Center)
                        Text("FINAL SCORE: $score / 30 PTS", fontSize = 18.sp, fontWeight = FontWeight.Black, color = ShadowColors.SparkGold)

                        Button(
                            onClick = {
                                currentQIdx = 0
                                score = 0
                                selectedAns = null
                                gameOver = false
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ShadowColors.BloodRed),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Replay Trial", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Question ${currentQIdx + 1} of 3", color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Score: $score pts", color = Color.White, fontWeight = FontWeight.Bold)
                }

                // Question Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = ShadowColors.CardBackground),
                    border = BorderStroke(1.dp, ShadowColors.BloodRed.copy(0.3f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = currentQ.text,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontFamily = FontFamily.Serif,
                        modifier = Modifier.padding(18.dp),
                        lineHeight = 22.sp
                    )
                }

                // Multi-choice buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    currentQ.choices.forEach { choice ->
                        val text = choice.text
                        val isCorrect = text == correctAnswerString
                        val isChosen = selectedAns == text
                        
                        val btnColor = if (selectedAns != null) {
                            if (isCorrect) ShadowColors.GrassGreen.copy(0.2f)
                            else if (isChosen) ShadowColors.BloodRed.copy(0.2f)
                            else ShadowColors.CardBackground
                        } else {
                            ShadowColors.CardBackground
                        }

                        val strokeColor = if (selectedAns != null) {
                            if (isCorrect) ShadowColors.GrassGreen
                            else if (isChosen) ShadowColors.BloodRed
                            else Color.DarkGray
                        } else {
                            Color.DarkGray
                        }

                        Button(
                            onClick = { handleAnswer(text) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = btnColor,
                                contentColor = Color.White
                            ),
                            border = BorderStroke(1.dp, strokeColor),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().testTag("trivia_ans_$text"),
                            contentPadding = PaddingValues(16.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, fontFamily = FontFamily.Serif)
                                if (selectedAns != null) {
                                    if (isCorrect) {
                                        Icon(Icons.Default.Check, contentDescription = "Correct", tint = ShadowColors.GrassGreen)
                                    } else if (isChosen) {
                                        Icon(Icons.Default.Close, contentDescription = "Incorrect", tint = ShadowColors.BloodRed)
                                    }
                                }
                            }
                        }
                    }
                }

                // Next Button
                if (selectedAns != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            if (currentQIdx == 2) {
                                gameOver = true
                                viewModel.saveMiniGameScore("Trivia", score)
                            } else {
                                currentQIdx++
                                selectedAns = null
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ShadowColors.MagicPurple),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("next_trivia_btn")
                    ) {
                        Text(if (currentQIdx == 2) "View Trial Finish" else "Next Secret Question", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// SOUL DASHBOARD
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: GameViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val character by viewModel.characterState.collectAsState()
    val scores by viewModel.scoresState.collectAsState()
    val inventory by viewModel.inventoryState.collectAsState()
    val spells by viewModel.spellsState.collectAsState()
    val quests by viewModel.questsState.collectAsState()

    var showQuestJournal by remember { mutableStateOf(false) }

    if (showQuestJournal) {
        QuestJournalDialog(quests = quests, onDismiss = { showQuestJournal = false })
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Soul Overview", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Return to Hub")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showQuestJournal = true },
                        modifier = Modifier.testTag("dashboard_top_bar_quest_log_btn")
                    ) {
                        val activeCount = quests.count { !it.isCompleted }
                        if (activeCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(
                                        containerColor = ShadowColors.BloodRed,
                                        contentColor = Color.White
                                    ) {
                                        Text("$activeCount")
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Star, contentDescription = "Quest Journal", tint = Color.White)
                            }
                        } else {
                            Icon(Icons.Default.Star, contentDescription = "Quest Journal", tint = Color.White)
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ShadowColors.DarkObsidian,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        containerColor = ShadowColors.DeepVoid,
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ShadowColors.DeepVoid)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // Header stats
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, ShadowColors.MagicPurple.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFF2C2C2C), Color(0xFF1A110D))
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Odyssey Stats", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text(if (character == null) "None" else "1 Hero", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Loot Claimed", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text("${inventory.size} items", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Runes Mastered", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text("${spells.size} spells", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Quests Active", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text("${quests.count { !it.isCompleted }} active", fontSize = 16.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Text("Historical Trials Log", fontWeight = FontWeight.Bold, color = ShadowColors.LightPurple, fontSize = 14.sp)

            if (scores.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(ShadowColors.CardBackground, RoundedCornerShape(12.dp))
                        .border(1.dp, Color.DarkGray, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.List, contentDescription = "Log empty", tint = Color.Gray, modifier = Modifier.size(32.dp))
                        Text("No trials conducted yet.", color = Color.Gray, fontSize = 12.sp)
                        Text("Complete trials of memory & wisdom to log scores.", fontSize = 10.sp, color = Color.DarkGray)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(scores) { result ->
                        val gameColor = if (result.gameType == "Memory") ShadowColors.MagicPurple else ShadowColors.BloodRed
                        Card(
                            colors = CardDefaults.cardColors(containerColor = ShadowColors.CardBackground),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp).fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Trial of ${result.gameType}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White,
                                        fontFamily = FontFamily.Serif
                                    )
                                    val dateStr = SimpleDateFormat("MMM dd, yyyy HH:mm", Locale.getDefault()).format(Date(result.timestamp))
                                    Text(dateStr, color = Color.Gray, fontSize = 10.sp, modifier = Modifier.padding(top = 2.dp))
                                }
                                
                                Text(
                                    text = "${result.score} pts",
                                    color = ShadowColors.SparkGold,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Black,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                }
            }

            // Global reset
            Button(
                onClick = { viewModel.resetCharacter() },
                colors = ButtonDefaults.buttonColors(containerColor = ShadowColors.BloodRed.copy(0.15f), contentColor = ShadowColors.BloodRed),
                border = BorderStroke(1.dp, ShadowColors.BloodRed),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("global_reset_btn")
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Dissolve character data")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Dissolve soul to Ashes (Full Reset)", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuestJournalDialog(
    quests: List<Quest>,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = ShadowColors.MagicPurple)
            ) {
                Text("CLOSE JOURNAL", fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
            }
        },
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Journal",
                    tint = ShadowColors.SoftCoral,
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = "Chronicle of Ashes",
                    color = Color.White,
                    fontFamily = FontFamily.Serif,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp
                )
            }
        },
        text = {
            Box(modifier = Modifier.height(380.dp)) {
                QuestLogContent(quests = quests)
            }
        },
        containerColor = ShadowColors.DarkObsidian,
        shape = RoundedCornerShape(24.dp),
        modifier = Modifier.testTag("quests_dialog_journal")
    )
}

@Composable
fun QuestLogContent(
    quests: List<Quest>,
    modifier: Modifier = Modifier
) {
    val activeQuests = quests.filter { !it.isCompleted }
    val completedQuests = quests.filter { it.isCompleted }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (quests.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp, bottom = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "No Quests",
                            tint = Color.Gray,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "No quests in your journal.",
                            color = Color.Gray,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                        Text(
                            text = "Forge a character and initiate your odyssey to seek destiny in the ashes.",
                            color = Color.Gray.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            // Active Quests Section
            if (activeQuests.isNotEmpty()) {
                item {
                    Text(
                        text = "ACTIVE ODYSSEYS",
                        color = ShadowColors.MagicPurple,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                items(activeQuests) { quest ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ShadowColors.DarkObsidian),
                        border = BorderStroke(1.dp, ShadowColors.MagicPurple.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("quest_active_${quest.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Star,
                                    contentDescription = "Active",
                                    tint = ShadowColors.SparkGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = quest.name,
                                    color = Color.White,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontFamily = FontFamily.Serif
                                )
                            }
                            
                            Text(
                                text = quest.description,
                                color = Color.LightGray,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )

                            // Current Objective Section
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(8.dp))
                                    .border(0.5.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
                                    .padding(8.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "CURRENT OBJECTIVE",
                                        color = ShadowColors.SparkGold,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = quest.objective,
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // Reward Section
                            if (quest.rewardText.isNotEmpty()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Reward",
                                        tint = ShadowColors.SoftCoral,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Reward: ${quest.rewardText}",
                                        color = ShadowColors.SoftCoral,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Completed Quests Section
            if (completedQuests.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "COMPLETED CHRONICLES",
                        color = Color.Gray,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.5.sp,
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }

                items(completedQuests) { quest ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ShadowColors.CardBackground.copy(alpha = 0.6f)),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.03f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("quest_completed_${quest.id}")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Completed",
                                    tint = ShadowColors.GrassGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = quest.name,
                                    color = Color.Gray,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Serif,
                                    style = androidx.compose.ui.text.TextStyle(
                                        textDecoration = androidx.compose.ui.text.style.TextDecoration.LineThrough
                                    )
                                )
                            }
                            
                            Text(
                                text = quest.description,
                                color = Color.Gray,
                                fontSize = 11.sp
                            )
                            
                            Text(
                                text = "✓ Objective accomplished",
                                color = ShadowColors.GrassGreen.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
