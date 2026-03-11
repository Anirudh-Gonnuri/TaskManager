package com.example.cia3

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.cia3.ui.screens.AddEditTaskScreen
import com.example.cia3.ui.screens.CalendarScreen
import com.example.cia3.ui.screens.DashboardScreen
import com.example.cia3.ui.screens.ManageScreen
import com.example.cia3.ui.screens.ProfileScreen
import com.example.cia3.ui.screens.TaskListScreen
import com.example.cia3.ui.theme.CIA3Theme
import com.example.cia3.ui.theme.GlassGray
import com.example.cia3.viewmodel.TaskViewModel
import com.example.cia3.viewmodel.TaskViewModelFactory

object Routes {
    const val DASHBOARD = "dashboard"
    const val CALENDAR = "calendar"
    const val TASK_LIST = "task_list"
    const val ADD_TASK = "add_task"
    const val EDIT_TASK = "edit_task/{taskId}"
    const val MANAGE = "manage"
    const val PROFILE = "profile"
    fun editTask(taskId: Int) = "edit_task/$taskId"
}

data class BottomNavItem(
    val label: String,
    val route: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CIA3Theme {
                val application = application as TaskManagerApplication
                val viewModel: TaskViewModel = viewModel(
                    factory = TaskViewModelFactory(application.repository)
                )
                TaskManagerApp(viewModel)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskManagerApp(viewModel: TaskViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val mainScreens = listOf(Routes.DASHBOARD, Routes.CALENDAR, Routes.TASK_LIST, Routes.MANAGE)
    val isMainScreen = currentRoute in mainScreens

    val bottomNavItems = listOf(
        BottomNavItem("Home", Routes.DASHBOARD, Icons.Filled.Home, Icons.Outlined.Home),
        BottomNavItem("Calendar", Routes.CALENDAR, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
        BottomNavItem("Tasks", Routes.TASK_LIST, Icons.Filled.ViewList, Icons.Outlined.ViewList),
        BottomNavItem("Settings", Routes.MANAGE, Icons.Filled.Settings, Icons.Outlined.Settings)
    )

    var selectedTabIndex by rememberSaveable { mutableIntStateOf(0) }

    when (currentRoute) {
        Routes.DASHBOARD -> selectedTabIndex = 0
        Routes.CALENDAR -> selectedTabIndex = 1
        Routes.TASK_LIST -> selectedTabIndex = 2
        Routes.MANAGE -> selectedTabIndex = 3
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),

        topBar = {
            if (isMainScreen) {
                TopAppBar(
                    title = {
                        Text(
                            "Task Manager",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    navigationIcon = {
                        // Hamburger menu → Settings/Manage
                        IconButton(onClick = {
                            selectedTabIndex = 3
                            navController.navigate(Routes.MANAGE) {
                                popUpTo(Routes.DASHBOARD) { saveState = true }
                                launchSingleTop = true; restoreState = true
                            }
                        }) {
                            Icon(Icons.Filled.Menu, "Settings", Modifier.size(24.dp))
                        }
                    },
                    actions = {
                        // Calendar icon → Calendar
                        IconButton(onClick = {
                            selectedTabIndex = 1
                            navController.navigate(Routes.CALENDAR) {
                                popUpTo(Routes.DASHBOARD) { saveState = true }
                                launchSingleTop = true; restoreState = true
                            }
                        }) {
                            Box(
                                Modifier.size(40.dp).clip(CircleShape)
                                    .background(Color(0xFFF0F0F0))
                                    .border(1.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.CalendarMonth, "Calendar", Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.width(4.dp))
                        // Profile icon → Profile
                        IconButton(onClick = {
                            navController.navigate(Routes.PROFILE) { launchSingleTop = true }
                        }) {
                            Box(
                                Modifier.size(40.dp).clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                    .border(1.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Person, "Profile", Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        },

        bottomBar = {
            if (isMainScreen) {
                // Figma-style glass bottom nav
                Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp)) {
                    Box(
                        Modifier.fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(50.dp), spotColor = Color.Black.copy(alpha = 0.08f))
                            .clip(RoundedCornerShape(50.dp))
                            .background(GlassGray)
                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(50.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            bottomNavItems.forEachIndexed { index, item ->
                                val isSelected = selectedTabIndex == index

                                if (isSelected) {
                                    // Active: wider pill with label
                                    Box(
                                        Modifier.clip(RoundedCornerShape(50.dp))
                                            .background(Color(0x33767A82))
                                            .padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(item.selectedIcon, item.label, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurface)
                                            Spacer(Modifier.width(5.dp))
                                            Text(item.label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface)
                                        }
                                    }
                                } else {
                                    // Inactive: circular icon
                                    Box(
                                        Modifier.size(44.dp).clip(CircleShape)
                                            .background(Color(0x33CECECE))
                                            .clickable {
                                                selectedTabIndex = index
                                                navController.navigate(item.route) {
                                                    popUpTo(Routes.DASHBOARD) { saveState = true }
                                                    launchSingleTop = true; restoreState = true
                                                }
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(item.unselectedIcon, item.label, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },

        floatingActionButton = {
            if (isMainScreen) {
                FloatingActionButton(
                    onClick = { navController.navigate(Routes.ADD_TASK) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    shape = CircleShape,
                    elevation = FloatingActionButtonDefaults.elevation(8.dp, 14.dp)
                ) {
                    Icon(Icons.Filled.Add, "Add Task", Modifier.size(28.dp))
                }
            }
        }
    ) { innerPadding ->
        AppNavigation(navController, viewModel, Modifier.padding(innerPadding))
    }
}

@Composable
fun AppNavigation(
    navController: NavHostController,
    viewModel: TaskViewModel,
    modifier: Modifier = Modifier
) {
    val tasks by viewModel.allTasks.collectAsState()
    val totalCount by viewModel.totalCount.collectAsState()
    val completedCount by viewModel.completedCount.collectAsState()
    val pendingCount by viewModel.pendingCount.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Routes.DASHBOARD,
        modifier = modifier,
        enterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) + fadeIn(tween(300)) },
        exitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Left, tween(300)) + fadeOut(tween(300)) },
        popEnterTransition = { slideIntoContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) + fadeIn(tween(300)) },
        popExitTransition = { slideOutOfContainer(AnimatedContentTransitionScope.SlideDirection.Right, tween(300)) + fadeOut(tween(300)) }
    ) {
        composable(Routes.DASHBOARD) {
            DashboardScreen(
                tasks, totalCount, completedCount, pendingCount,
                onToggleCompletion = { viewModel.toggleCompletion(it) }
            )
        }

        composable(Routes.CALENDAR) {
            CalendarScreen(
                tasks,
                onToggleCompletion = { viewModel.toggleCompletion(it) }
            )
        }

        composable(Routes.TASK_LIST) {
            TaskListScreen(
                tasks,
                onEditTask = { navController.navigate(Routes.editTask(it.taskId)) },
                onDeleteTask = { viewModel.delete(it) },
                onToggleCompletion = { viewModel.toggleCompletion(it) }
            )
        }

        composable(Routes.ADD_TASK) {
            AddEditTaskScreen(null, onSave = { viewModel.insert(it); navController.popBackStack() }, onBack = { navController.popBackStack() })
        }

        composable(
            Routes.EDIT_TASK,
            arguments = listOf(navArgument("taskId") { type = NavType.IntType })
        ) { entry ->
            val taskId = entry.arguments?.getInt("taskId") ?: return@composable
            val taskState = remember(taskId) { viewModel.getTaskById(taskId) }
            val task by taskState.collectAsState()
            task?.let { existingTask ->
                AddEditTaskScreen(
                    existingTask,
                    onSave = { viewModel.update(it); navController.popBackStack() },
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(Routes.MANAGE) {
            ManageScreen(tasks, onDeleteTask = { viewModel.delete(it) })
        }

        composable(Routes.PROFILE) {
            ProfileScreen(totalCount, completedCount, pendingCount, onBack = { navController.popBackStack() })
        }
    }
}