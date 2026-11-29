package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.BottomNavTab
import com.example.ui.QuickMartViewModel
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CreamyBackground
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricOrange
import com.example.ui.theme.GlossyPurple
import com.example.ui.theme.GlossyPurpleSurface
import com.example.ui.theme.PureWhiteCard

@Composable
fun MainHostScreen(
  viewModel: QuickMartViewModel,
  onOpenCart: () -> Unit,
  onOpenLogin: () -> Unit,
  onOpenFullDroneTracking: () -> Unit,
  modifier: Modifier = Modifier
) {
  val activeTab by viewModel.activeBottomTab.collectAsStateWithLifecycle()
  val activeOrder by viewModel.activeOrder.collectAsStateWithLifecycle()
  val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

  val navContainerColor = MaterialTheme.colorScheme.surface
  val navContentColor = MaterialTheme.colorScheme.onSurface
  val navOutlineColor = MaterialTheme.colorScheme.outline
  val navIndicatorColor = if (isDarkMode) GlossyPurple.copy(alpha = 0.28f) else GlossyPurpleSurface
  val navUnselectedColor = if (isDarkMode) Color(0xFF94A3B8) else Color(0xFF64748B)

  // BackHandler to navigate back to Home if on secondary tab
  if (activeTab != BottomNavTab.HOME) {
    BackHandler {
      viewModel.setBottomTab(BottomNavTab.HOME)
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    bottomBar = {
      // 5-Tab Navigation Bar: glossy pitch black in dark mode, pure white in light mode
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .navigationBarsPadding(),
        color = navContainerColor,
        shadowElevation = if (isDarkMode) 0.dp else 10.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, navOutlineColor)
      ) {
        NavigationBar(
          containerColor = navContainerColor,
          contentColor = navContentColor,
          tonalElevation = 0.dp,
          modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .testTag("bottom_nav_bar")
        ) {
          // Tab 1: Home
          NavigationBarItem(
            selected = activeTab == BottomNavTab.HOME,
            onClick = { viewModel.setBottomTab(BottomNavTab.HOME) },
            icon = {
              Icon(
                imageVector = Icons.Default.Home,
                contentDescription = "Home",
                modifier = Modifier.size(22.dp)
              )
            },
            label = {
              Text(
                text = "Home",
                fontSize = 11.sp,
                fontWeight = if (activeTab == BottomNavTab.HOME) FontWeight.Black else FontWeight.Medium
              )
            },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = GlossyPurple,
              selectedTextColor = GlossyPurple,
              indicatorColor = navIndicatorColor,
              unselectedIconColor = navUnselectedColor,
              unselectedTextColor = navUnselectedColor
            ),
            modifier = Modifier.testTag("nav_tab_home")
          )

          // Tab 2: Categories
          NavigationBarItem(
            selected = activeTab == BottomNavTab.CATEGORIES,
            onClick = { viewModel.setBottomTab(BottomNavTab.CATEGORIES) },
            icon = {
              Icon(
                imageVector = Icons.Default.Category,
                contentDescription = "Categories",
                modifier = Modifier.size(22.dp)
              )
            },
            label = {
              Text(
                text = "Categories",
                fontSize = 11.sp,
                fontWeight = if (activeTab == BottomNavTab.CATEGORIES) FontWeight.Black else FontWeight.Medium
              )
            },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = GlossyPurple,
              selectedTextColor = GlossyPurple,
              indicatorColor = navIndicatorColor,
              unselectedIconColor = navUnselectedColor,
              unselectedTextColor = navUnselectedColor
            ),
            modifier = Modifier.testTag("nav_tab_categories")
          )

          // Tab 3: Drone/Orders
          NavigationBarItem(
            selected = activeTab == BottomNavTab.ORDERS,
            onClick = { viewModel.setBottomTab(BottomNavTab.ORDERS) },
            icon = {
              BadgedBox(
                badge = {
                  if (activeOrder != null) {
                    Box(
                      modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(ElectricOrange)
                    )
                  }
                }
              ) {
                Icon(
                  painter = painterResource(id = R.drawable.ic_drone),
                  contentDescription = "Drone/Orders",
                  modifier = Modifier.size(24.dp)
                )
              }
            },
            label = {
              Text(
                text = "Drone/Orders",
                fontSize = 10.sp,
                fontWeight = if (activeTab == BottomNavTab.ORDERS) FontWeight.Black else FontWeight.Medium
              )
            },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = GlossyPurple,
              selectedTextColor = GlossyPurple,
              indicatorColor = navIndicatorColor,
              unselectedIconColor = navUnselectedColor,
              unselectedTextColor = navUnselectedColor
            ),
            modifier = Modifier.testTag("nav_tab_orders")
          )

          // Tab 4: Wishlist
          NavigationBarItem(
            selected = activeTab == BottomNavTab.WISHLIST,
            onClick = { viewModel.setBottomTab(BottomNavTab.WISHLIST) },
            icon = {
              Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Wishlist",
                modifier = Modifier.size(22.dp)
              )
            },
            label = {
              Text(
                text = "Wishlist",
                fontSize = 11.sp,
                fontWeight = if (activeTab == BottomNavTab.WISHLIST) FontWeight.Black else FontWeight.Medium
              )
            },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = GlossyPurple,
              selectedTextColor = GlossyPurple,
              indicatorColor = navIndicatorColor,
              unselectedIconColor = navUnselectedColor,
              unselectedTextColor = navUnselectedColor
            ),
            modifier = Modifier.testTag("nav_tab_wishlist")
          )

          // Tab 5: Account
          NavigationBarItem(
            selected = activeTab == BottomNavTab.ACCOUNT,
            onClick = { viewModel.setBottomTab(BottomNavTab.ACCOUNT) },
            icon = {
              Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Account",
                modifier = Modifier.size(22.dp)
              )
            },
            label = {
              Text(
                text = "Account",
                fontSize = 11.sp,
                fontWeight = if (activeTab == BottomNavTab.ACCOUNT) FontWeight.Black else FontWeight.Medium
              )
            },
            colors = NavigationBarItemDefaults.colors(
              selectedIconColor = GlossyPurple,
              selectedTextColor = GlossyPurple,
              indicatorColor = navIndicatorColor,
              unselectedIconColor = navUnselectedColor,
              unselectedTextColor = navUnselectedColor
            ),
            modifier = Modifier.testTag("nav_tab_account")
          )
        }
      }
    }
  ) { paddingValues ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      Crossfade(targetState = activeTab, label = "tabTransition") { tab ->
        when (tab) {
          BottomNavTab.HOME -> {
            HomeScreen(
              viewModel = viewModel,
              onOpenCart = onOpenCart,
              onOpenLogin = onOpenLogin
            )
          }
          BottomNavTab.CATEGORIES -> {
            CategoriesScreen(
              viewModel = viewModel,
              onCategorySelected = { category ->
                viewModel.selectCategory(category)
                viewModel.setBottomTab(BottomNavTab.HOME)
              }
            )
          }
          BottomNavTab.ORDERS -> {
            OrdersScreen(
              viewModel = viewModel,
              onTrackDrone = { _ ->
                onOpenFullDroneTracking()
              }
            )
          }
          BottomNavTab.WISHLIST -> {
            WishlistScreen(
              viewModel = viewModel,
              onProductClick = { product ->
                viewModel.openProductDetail(product)
              }
            )
          }
          BottomNavTab.ACCOUNT -> {
            AccountScreen(
              viewModel = viewModel
            )
          }
        }
      }
    }
  }
}
