package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.window.Dialog
import com.example.ui.components.ThemeSwitch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.repository.ProductCatalog
import com.example.ui.BottomNavTab
import com.example.ui.ProductFilterOption
import com.example.ui.ProductSortOption
import com.example.ui.QuickMartViewModel
import com.example.ui.components.FastScrollButton
import com.example.ui.components.LocationDeliveryCard
import com.example.ui.components.ProductCard
import com.example.ui.components.QuickMartLogoBadge
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CreamyBackground
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricOrange
import com.example.ui.theme.GlossyDarkHeaderGradient
import com.example.ui.theme.GlossyHeaderGradient
import com.example.ui.theme.GlossyPitchBorder
import com.example.ui.theme.GlossyPitchCard
import com.example.ui.theme.GlossyPitchFieldBg
import com.example.ui.theme.GlossyPitchSurface
import com.example.ui.theme.GlossyPurple
import com.example.ui.theme.GlossyPurpleContrast
import com.example.ui.theme.GlossyPurpleDark
import com.example.ui.theme.GlossyPurpleSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.SoftSurface
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
  viewModel: QuickMartViewModel,
  onOpenCart: () -> Unit,
  onOpenLogin: () -> Unit,
  modifier: Modifier = Modifier
) {
  val cartState by viewModel.cartState.collectAsStateWithLifecycle()
  val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
  val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
  val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()
  val sortOption by viewModel.selectedSortOption.collectAsStateWithLifecycle()
  val filterOption by viewModel.selectedFilterOption.collectAsStateWithLifecycle()
  val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

  var isSortMenuExpanded by remember { mutableStateOf(false) }
  var isLocationDialogOpen by remember { mutableStateOf(false) }

  val gridState = rememberLazyGridState()
  val coroutineScope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  val showFastScroll by remember {
    derivedStateOf { gridState.firstVisibleItemIndex > 5 }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    snackbarHost = { SnackbarHost(snackbarHostState) },
    topBar = {
      // 1. Top App Bar: Multi-depth Glossy Purple or Pitch Black Header
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .background(if (isDarkMode) GlossyDarkHeaderGradient else GlossyHeaderGradient),
        color = Color.Transparent,
        shadowElevation = if (isDarkMode) 0.dp else 6.dp
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
          // Top Row: Logo, Location Picker ("Deliver to: [Address] - change"), and Action Icons
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            // Location Picker with Glossy Purple theme
            Row(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable { isLocationDialogOpen = true }
                .padding(vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(32.dp)
                  .clip(CircleShape)
                  .background(PureWhite.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = Icons.Default.LocationOn,
                  contentDescription = "Delivery Location",
                  tint = PureWhite,
                  modifier = Modifier.size(18.dp)
                )
              }
              Spacer(modifier = Modifier.width(8.dp))
              Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Text(
                    text = "Deliver to:",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = PureWhite.copy(alpha = 0.82f),
                    fontSize = 11.sp
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "change",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = ElectricOrange,
                    fontSize = 11.sp
                  )
                }
                Text(
                  text = userProfile.deliveryAddress,
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Bold,
                  color = PureWhite,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                  fontSize = 12.sp
                )
              }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right header actions: ThemeSwitch, Profile, and Cart with live count badge
            Row(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              // Sun / Moon Mode Switch
              ThemeSwitch(
                isDarkMode = isDarkMode,
                onToggle = { viewModel.toggleDarkMode() }
              )

              // Profile
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = PureWhite.copy(alpha = 0.18f),
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .clickable(onClick = onOpenLogin)
                  .testTag("header_profile_button")
              ) {
                Box(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    imageVector = Icons.Default.AccountCircle,
                    contentDescription = "User Account",
                    tint = PureWhite,
                    modifier = Modifier.size(18.dp)
                  )
                }
              }

              // Cart Button with live count badge
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = PureWhite,
                modifier = Modifier
                  .clip(RoundedCornerShape(10.dp))
                  .clickable(onClick = onOpenCart)
                  .testTag("header_cart_button")
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  BadgedBox(
                    badge = {
                      if (cartState.itemCount > 0) {
                        Badge(
                          containerColor = ElectricOrange,
                          contentColor = PureWhite
                        ) {
                          Text(
                            text = cartState.itemCount.toString(),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold
                          )
                        }
                      }
                    }
                  ) {
                    Icon(
                      imageVector = Icons.Default.ShoppingBag,
                      contentDescription = "Shopping Cart",
                      tint = GlossyPurple,
                      modifier = Modifier.size(18.dp)
                    )
                  }
                  if (cartState.itemCount > 0) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "₹${cartState.total.toInt()}",
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Black,
                      color = GlossyPurple
                    )
                  }
                }
              }
            }
          }

          Spacer(modifier = Modifier.height(10.dp))

          // Pure White Search Bar inside Glossy Purple Header
          OutlinedTextField(
            value = searchQuery,
            onValueChange = viewModel::updateSearchQuery,
            placeholder = { Text("Search sabzi, pharmacy, tech (e.g. aloo, dawa, cable)...", color = Color(0xFF64748B), fontSize = 13.sp) },
            leadingIcon = {
              Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search",
                tint = ElectricOrange
              )
            },
            trailingIcon = {
              if (searchQuery.isNotEmpty()) {
                IconButton(onClick = { viewModel.updateSearchQuery("") }) {
                  Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = "Clear search",
                    tint = Color(0xFF64748B)
                  )
                }
              }
            },
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
              focusedContainerColor = if (isDarkMode) GlossyPitchFieldBg else PureWhite,
              unfocusedContainerColor = if (isDarkMode) GlossyPitchFieldBg else PureWhite,
              focusedBorderColor = if (isDarkMode) GlossyPurple else PureWhite,
              unfocusedBorderColor = if (isDarkMode) GlossyPitchBorder else PureWhite,
              focusedTextColor = if (isDarkMode) Color.White else DeepObsidian,
              unfocusedTextColor = if (isDarkMode) Color.White else DeepObsidian
            ),
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("search_input")
          )

          // Quick Synonym & Typo Test Chips
          Spacer(modifier = Modifier.height(8.dp))
          LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
          ) {
            val synonyms = listOf(
              "poato" to "Poato (Typo Test)",
              "aluu" to "Aluu (Hindi)",
              "aalo" to "Aalo (Hindi)",
              "batata" to "Batata (Marathi)",
              "tamatar" to "Tamatar",
              "pyaz" to "Pyaz",
              "dawa" to "Dawa",
              "cable" to "Cable"
            )
            items(synonyms) { (term, label) ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (searchQuery.equals(term, ignoreCase = true)) ElectricOrange else PureWhite.copy(alpha = 0.22f),
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { viewModel.updateSearchQuery(term) }
              ) {
                Text(
                  text = label,
                  style = MaterialTheme.typography.labelSmall,
                  color = PureWhite,
                  fontWeight = FontWeight.Bold,
                  fontSize = 10.sp,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
              }
            }
          }
        }
      }
    },
    bottomBar = {
      // Sticky Bottom Cart Bar
      AnimatedVisibility(
        visible = cartState.itemCount > 0,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut()
      ) {
        Surface(
          color = Color.Transparent,
          modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(18.dp),
            color = GlossyPurple,
            shadowElevation = 8.dp,
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(18.dp))
              .clickable(onClick = onOpenCart)
              .testTag("floating_cart_banner")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(PureWhite.copy(alpha = 0.2f)),
                  contentAlignment = Alignment.Center
                ) {
                  Icon(
                    painter = painterResource(id = R.drawable.ic_drone),
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(22.dp)
                  )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                  Text(
                    text = "${cartState.itemCount} items • ₹${cartState.total.toInt()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black,
                    color = PureWhite
                  )
                  Text(
                    text = "8-Min Sky-Corridor Drone Delivery",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.88f),
                    fontSize = 11.sp
                  )
                }
              }

              Surface(
                shape = RoundedCornerShape(12.dp),
                color = ElectricOrange,
                modifier = Modifier.clip(RoundedCornerShape(12.dp))
              ) {
                Text(
                  text = "View Cart →",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Black,
                  color = PureWhite,
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
              }
            }
          }
        }
      }
    }
  ) { paddingValues ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
    ) {
      LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        state = gridState,
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 120.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
      ) {
        // 2. Promo Banners: Horizontal scroll with "Express Drone Active" and "FIRSTFREE" coupons
        item(span = { GridItemSpan(2) }) {
          Column(modifier = Modifier.fillMaxWidth()) {
            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              // Promo Banner 1: "Express Drone Active"
              item {
                Card(
                  shape = RoundedCornerShape(20.dp),
                  colors = CardDefaults.cardColors(containerColor = GlossyPurple),
                  elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                  modifier = Modifier
                    .width(300.dp)
                    .height(130.dp)
                    .testTag("promo_express_drone")
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                          modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF10B981))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                          text = "EXPRESS DRONE ACTIVE",
                          style = MaterialTheme.typography.labelSmall,
                          color = Color(0xFFA7F3D0),
                          fontWeight = FontWeight.Black,
                          letterSpacing = 0.5.sp,
                          fontSize = 10.sp
                        )
                      }
                      Spacer(modifier = Modifier.height(6.dp))
                      Text(
                        text = "Everything in 10 Mins Via Air",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = PureWhite
                      )
                      Spacer(modifier = Modifier.height(2.dp))
                      Text(
                        text = "DX-204 Sky-Corridor cruising at 42m altitude directly to your roof.",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.88f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                      )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                      modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.2f)),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(
                        painter = painterResource(id = R.drawable.ic_drone),
                        contentDescription = "Drone DX-204",
                        tint = PureWhite,
                        modifier = Modifier.size(28.dp)
                      )
                    }
                  }
                }
              }

              // Promo Banner 2: "FIRSTFREE" Coupon
              item {
                Card(
                  shape = RoundedCornerShape(20.dp),
                  colors = CardDefaults.cardColors(containerColor = ElectricOrange),
                  elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                  modifier = Modifier
                    .width(300.dp)
                    .height(130.dp)
                    .clickable {
                      viewModel.applyCoupon("FIRSTFREE")
                      coroutineScope.launch {
                        snackbarHostState.showSnackbar("Coupon FIRSTFREE applied! 100% OFF Delivery Fee")
                      }
                    }
                    .testTag("promo_coupon_firstfree")
                ) {
                  Row(
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Column(modifier = Modifier.weight(1f)) {
                      Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                          shape = RoundedCornerShape(6.dp),
                          color = PureWhite
                        ) {
                          Text(
                            text = "COUPON: FIRSTFREE",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricOrange,
                            fontWeight = FontWeight.Black,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                          )
                        }
                      }
                      Spacer(modifier = Modifier.height(6.dp))
                      Text(
                        text = "100% FREE Delivery",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Black,
                        color = PureWhite
                      )
                      Spacer(modifier = Modifier.height(2.dp))
                      Text(
                        text = "Tap to apply FIRSTFREE coupon and save ₹15 on your first drone dispatch!",
                        style = MaterialTheme.typography.bodySmall,
                        color = PureWhite.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                      )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                      modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(PureWhite.copy(alpha = 0.2f)),
                      contentAlignment = Alignment.Center
                    ) {
                      Icon(
                        imageVector = Icons.Default.ContentCopy,
                        contentDescription = "Apply Coupon",
                        tint = PureWhite,
                        modifier = Modifier.size(24.dp)
                      )
                    }
                  }
                }
              }

              // Promo Banner 3: Desi Mandi Fresh
              item {
                Card(
                  shape = RoundedCornerShape(20.dp),
                  colors = CardDefaults.cardColors(containerColor = DeepObsidian),
                  elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                  modifier = Modifier
                    .width(280.dp)
                    .height(130.dp)
                ) {
                  Column(
                    modifier = Modifier
                      .fillMaxSize()
                      .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                  ) {
                    Text(
                      text = "DESI MANDI HARVEST",
                      style = MaterialTheme.typography.labelSmall,
                      color = ElectricOrange,
                      fontWeight = FontWeight.Black,
                      fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = "Up to 30% OFF Desi Sabzi",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Black,
                      color = PureWhite
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                      text = "Daily farm-fresh Tamatar, Palak, Pyaz & seasonal fruits.",
                      style = MaterialTheme.typography.bodySmall,
                      color = PureWhite.copy(alpha = 0.8f),
                      fontSize = 11.sp
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Filter & Sort Toolbar
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              // Filter chips (All, In Stock, Under ₹100, Heavy)
              LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
              ) {
                items(ProductFilterOption.entries) { opt ->
                  val isFilterSelected = filterOption == opt
                  Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isFilterSelected) GlossyPurple else (if (isDarkMode) GlossyPitchCard else PureWhiteCard),
                    border = androidx.compose.foundation.BorderStroke(
                      1.dp,
                      if (isFilterSelected) GlossyPurple else (if (isDarkMode) GlossyPitchBorder else CardBorder)
                    ),
                    modifier = Modifier
                      .clip(RoundedCornerShape(12.dp))
                      .clickable { viewModel.setFilterOption(opt) }
                      .testTag("filter_option_${opt.name.lowercase()}")
                  ) {
                    Text(
                      text = opt.label,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = if (isFilterSelected) FontWeight.Bold else FontWeight.Medium,
                      color = if (isFilterSelected) PureWhite else (if (isDarkMode) Color.White else DeepObsidian),
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.width(8.dp))

              // Sort dropdown trigger
              Box {
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (isDarkMode) GlossyPitchCard else PureWhiteCard,
                  border = androidx.compose.foundation.BorderStroke(1.dp, if (isDarkMode) GlossyPitchBorder else CardBorder),
                  modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { isSortMenuExpanded = true }
                    .testTag("sort_button")
                ) {
                  Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                  ) {
                    Icon(
                      imageVector = Icons.Default.Sort,
                      contentDescription = "Sort Products",
                      tint = ElectricOrange,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = sortOption.label,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = if (isDarkMode) Color.White else DeepObsidian
                    )
                  }
                }

                DropdownMenu(
                  expanded = isSortMenuExpanded,
                  onDismissRequest = { isSortMenuExpanded = false }
                ) {
                  ProductSortOption.entries.forEach { opt ->
                    DropdownMenuItem(
                      text = {
                        Text(
                          text = opt.label,
                          fontWeight = if (sortOption == opt) FontWeight.Bold else FontWeight.Normal,
                          color = if (sortOption == opt) GlossyPurple else (if (isDarkMode) Color.White else DeepObsidian)
                        )
                      },
                      onClick = {
                        viewModel.setSortOption(opt)
                        isSortMenuExpanded = false
                      }
                    )
                  }
                }
              }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Category Filter Pills
            LazyRow(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier.fillMaxWidth()
            ) {
              items(ProductCatalog.categories) { category ->
                val isSelected = selectedCategory == category
                Surface(
                  shape = RoundedCornerShape(12.dp),
                  color = if (isSelected) GlossyPurple else (if (isDarkMode) GlossyPitchCard else PureWhiteCard),
                  border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isSelected) GlossyPurple else (if (isDarkMode) GlossyPitchBorder else CardBorder)
                  ),
                  modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { viewModel.selectCategory(category) }
                    .testTag("category_pill_${category.replace(" ", "_")}")
                ) {
                  Text(
                    text = category,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    color = if (isSelected) PureWhite else (if (isDarkMode) Color.White else DeepObsidian),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                  )
                }
              }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Section Header: Available Groceries
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = if (searchQuery.isNotBlank()) "Results for \"$searchQuery\" (${filteredProducts.size})" else "$selectedCategory (${filteredProducts.size})",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = if (isDarkMode) Color.White else DeepObsidian
              )
              Text(
                text = "⚡ 10-Min Drone Arrival",
                style = MaterialTheme.typography.labelSmall,
                color = ElectricOrange,
                fontWeight = FontWeight.Bold
              )
            }
          }
        }

        // Product Cards Grid
        items(filteredProducts, key = { it.id }) { product ->
          val quantity = cartState.items.find { it.product.id == product.id }?.quantity ?: 0
          val isWishlisted = viewModel.isProductWishlisted(product.id)

          ProductCard(
            product = product,
            cartQuantity = quantity,
            isWishlisted = isWishlisted,
            onAddToCart = { viewModel.addToCart(product) },
            onDecrement = { viewModel.decrementQuantity(product.id) },
            onIncrement = { viewModel.addToCart(product) },
            onToggleWishlist = { viewModel.toggleWishlist(product.id) },
            onClick = { viewModel.openProductDetail(product) }
          )
        }
      }

      // Address Selection Dialog with "Continue with Current Location"
      if (isLocationDialogOpen) {
        Dialog(onDismissRequest = { isLocationDialogOpen = false }) {
          Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth().padding(16.dp)
          ) {
            Column(modifier = Modifier.padding(20.dp)) {
              Text(
                text = "Choose Delivery Location",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "Autonomous drones require verified rooftop landing coordinates.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF64748B)
              )

              Spacer(modifier = Modifier.height(16.dp))

              // Permission-Protected Current Location Card
              LocationDeliveryCard(
                viewModel = viewModel,
                isDarkMode = isDarkMode,
                onLocationSelected = { _, _ ->
                  isLocationDialogOpen = false
                }
              )

              Spacer(modifier = Modifier.height(14.dp))

              Text(
                text = "Saved Addresses:",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF64748B)
              )

              Spacer(modifier = Modifier.height(8.dp))

              if (userProfile.savedAddresses.isEmpty()) {
                Text(
                  text = "No saved addresses yet. Use your current location above or sign in with Google.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(vertical = 4.dp)
                )
              } else {
                userProfile.savedAddresses.forEach { addr ->
                  val isSelected = userProfile.deliveryAddress == addr
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) {
                      if (isDarkMode) GlossyPitchSurface else GlossyPurpleSurface
                    } else {
                      MaterialTheme.colorScheme.surfaceVariant
                    },
                    border = androidx.compose.foundation.BorderStroke(
                      1.dp,
                      if (isSelected) GlossyPurple else MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                      .fillMaxWidth()
                      .padding(vertical = 4.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .clickable {
                        viewModel.selectSavedAddress(addr)
                        isLocationDialogOpen = false
                      }
                  ) {
                    Row(
                      modifier = Modifier.padding(10.dp),
                      verticalAlignment = Alignment.CenterVertically
                    ) {
                      Icon(imageVector = Icons.Default.LocationOn, contentDescription = null, tint = GlossyPurple, modifier = Modifier.size(16.dp))
                      Spacer(modifier = Modifier.width(8.dp))
                      Text(text = addr, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.weight(1f))
                      if (isSelected) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, tint = GlossyPurple, modifier = Modifier.size(16.dp))
                      }
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
              ) {
                androidx.compose.material3.TextButton(onClick = { isLocationDialogOpen = false }) {
                  Text("Close", fontWeight = FontWeight.Bold)
                }
              }
            }
          }
        }
      }

      // Fast Scroll to Top Button
      FastScrollButton(
        visible = showFastScroll,
        totalItems = filteredProducts.size,
        onClick = {
          coroutineScope.launch {
            gridState.animateScrollToItem(0)
          }
        },
        modifier = Modifier.align(Alignment.BottomEnd)
      )
    }
  }
}
