package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalFlorist
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.Product
import com.example.ui.components.OutOfStockNotice
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricOrange
import com.example.ui.theme.ElectricOrangeSurface
import com.example.ui.theme.GlossyPurple
import com.example.ui.theme.GlossyPurpleContrast
import com.example.ui.theme.GlossyPurpleSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.PureWhiteCard
import com.example.ui.theme.SkyCorridorCyan
import com.example.ui.theme.SoftSurface

@Composable
fun ProductDetailDialog(
  product: Product,
  cartQuantity: Int,
  isWishlisted: Boolean = false,
  onAddToCart: () -> Unit,
  onDecrement: () -> Unit = {},
  onToggleWishlist: () -> Unit = {},
  onDismiss: () -> Unit
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    if (!product.inStock) {
      OutOfStockNotice(
        productName = product.name,
        onDismiss = onDismiss
      )
    } else {
      Surface(
        modifier = Modifier
          .fillMaxSize()
          .background(Color.Black.copy(alpha = 0.5f))
          .statusBarsPadding(),
        color = Color.Transparent
      ) {
        Column(
          modifier = Modifier.fillMaxSize(),
          verticalArrangement = Arrangement.Bottom
        ) {
          // Semi-transparent dismiss tap area at top
          Spacer(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth()
              .clickable(onClick = onDismiss)
          )

          // Main bottom modal sheet containing comprehensive product details
          Surface(
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 16.dp,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("product_detail_screen")
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
              // Drag handle
              Box(
                modifier = Modifier
                  .size(width = 44.dp, height = 4.dp)
                  .clip(RoundedCornerShape(2.dp))
                  .background(Color(0xFFCBD5E1))
                  .align(Alignment.CenterHorizontally)
              )

              Spacer(modifier = Modifier.height(14.dp))

              // Top Bar with Category, Back/Close & Wishlist
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = GlossyPurpleSurface,
                  border = androidx.compose.foundation.BorderStroke(1.dp, GlossyPurple.copy(alpha = 0.4f))
                ) {
                  Text(
                    text = product.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = GlossyPurpleContrast,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                  )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  // Wishlist button
                  IconButton(
                    onClick = onToggleWishlist,
                    modifier = Modifier
                      .size(36.dp)
                      .clip(CircleShape)
                      .background(if (isWishlisted) ElectricOrangeSurface else SoftSurface)
                      .border(1.dp, if (isWishlisted) ElectricOrange else CardBorder, CircleShape)
                  ) {
                    Icon(
                      imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                      contentDescription = "Wishlist",
                      tint = if (isWishlisted) ElectricOrange else Color(0xFF64748B),
                      modifier = Modifier.size(18.dp)
                    )
                  }

                  // Close button
                  IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                      .size(36.dp)
                      .clip(CircleShape)
                      .background(SoftSurface)
                      .border(1.dp, CardBorder, CircleShape)
                  ) {
                    Icon(
                      imageVector = Icons.Default.Close,
                      contentDescription = "Close",
                      tint = DeepObsidian,
                      modifier = Modifier.size(18.dp)
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              // Hero Product Image with Badges
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(230.dp)
                  .clip(RoundedCornerShape(22.dp))
                  .background(Color(0xFFF1F5F9))
              ) {
                AsyncImage(
                  model = product.imageUrl,
                  contentDescription = product.name,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier.fillMaxSize()
                )

                // Stock Left Alert Pill (Top Left)
                Box(
                  modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                      if (product.isLowStock) ElectricOrange else Color(0xFF059669)
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      imageVector = if (product.isLowStock) Icons.Default.ElectricBolt else Icons.Default.Check,
                      contentDescription = null,
                      tint = PureWhite,
                      modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                      text = product.stockBadgeText,
                      style = MaterialTheme.typography.labelSmall,
                      color = PureWhite,
                      fontWeight = FontWeight.Black,
                      fontSize = 11.sp
                    )
                  }
                }

                // Discount percentage (Top Right)
                if (product.discountPercent > 0) {
                  Box(
                    modifier = Modifier
                      .align(Alignment.TopEnd)
                      .padding(10.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(ElectricOrange)
                      .padding(horizontal = 10.dp, vertical = 5.dp)
                  ) {
                    Text(
                      text = "${product.discountPercent}% OFF",
                      style = MaterialTheme.typography.labelSmall,
                      color = PureWhite,
                      fontWeight = FontWeight.Black,
                      fontSize = 11.sp
                    )
                  }
                }

                // Drone Payload Weight Tag (Bottom Left)
                Box(
                  modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DeepObsidian.copy(alpha = 0.88f))
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      painter = painterResource(id = R.drawable.ic_drone),
                      contentDescription = null,
                      tint = SkyCorridorCyan,
                      modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                      text = "Weight: ${product.formattedWeight} (${product.unitLabel})",
                      style = MaterialTheme.typography.labelSmall,
                      color = PureWhite,
                      fontWeight = FontWeight.Bold,
                      fontSize = 11.sp
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(16.dp))

              // Product Title & Brand
              Text(
                text = product.name,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onSurface,
                lineHeight = 28.sp
              )

              Spacer(modifier = Modifier.height(4.dp))

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Brand: ${product.brand} • ${product.unitLabel}",
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.SemiBold,
                  color = Color(0xFF64748B)
                )

                // Rating & Review Count
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = Color(0xFFF59E0B),
                    modifier = Modifier.size(16.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text(
                    text = "${product.rating} (${product.reviewCount} reviews)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              // Price and Stock Status Card
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Column {
                    Row(verticalAlignment = Alignment.Bottom) {
                      Text(
                        text = product.formattedPrice,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.onSurface
                      )
                      if (product.originalPrice > product.price) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                          text = "MRP ${product.formattedOriginalPrice}",
                          style = MaterialTheme.typography.bodyMedium,
                          color = Color(0xFF94A3B8),
                          textDecoration = TextDecoration.LineThrough,
                          modifier = Modifier.padding(bottom = 3.dp)
                        )
                      }
                    }
                    Text(
                      text = "(Inclusive of all taxes)",
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFF94A3B8),
                      fontSize = 10.sp
                    )
                  }

                  // Stock left badge inside price row
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (product.isLowStock) Color(0xFFFEF3C7) else Color(0xFFECFDF5),
                    border = androidx.compose.foundation.BorderStroke(
                      1.dp,
                      if (product.isLowStock) Color(0xFFF59E0B) else Color(0xFF10B981)
                    )
                  ) {
                    Column(
                      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                      horizontalAlignment = Alignment.End
                    ) {
                      Text(
                        text = "STOCK LEFT",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (product.isLowStock) Color(0xFFB45309) else Color(0xFF047857),
                        fontWeight = FontWeight.Black,
                        fontSize = 9.sp
                      )
                      Text(
                        text = "${product.stockLeft} units available",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (product.isLowStock) Color(0xFFB45309) else Color(0xFF047857),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              // Full Product Description
              Text(
                text = "Product Details & Overview",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = product.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 22.sp
              )

              Spacer(modifier = Modifier.height(14.dp))

              // Sourcing, Freshness, Culinary Usage & Storage Specs Box
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  // Sourcing & Mandi Origin
                  Row(verticalAlignment = Alignment.Top) {
                    Icon(
                      imageVector = Icons.Default.LocationOn,
                      contentDescription = null,
                      tint = GlossyPurple,
                      modifier = Modifier.size(18.dp).padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(
                        text = "Sourcing & Origin",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                      )
                      Text(
                        text = product.origin,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                      )
                    }
                  }

                  Spacer(modifier = Modifier.height(10.dp))

                  // Freshness Guarantee
                  Row(verticalAlignment = Alignment.Top) {
                    Icon(
                      imageVector = Icons.Default.LocalFlorist,
                      contentDescription = null,
                      tint = Color(0xFF10B981),
                      modifier = Modifier.size(18.dp).padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(
                        text = "Quality & Freshness Guarantee",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                      )
                      Text(
                        text = product.freshness,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                      )
                    }
                  }

                  Spacer(modifier = Modifier.height(10.dp))

                  // Recommended Usage
                  Row(verticalAlignment = Alignment.Top) {
                    Icon(
                      imageVector = Icons.Default.Restaurant,
                      contentDescription = null,
                      tint = ElectricOrange,
                      modifier = Modifier.size(18.dp).padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(
                        text = "Recommended Daily Usage",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                      )
                      Text(
                        text = product.usage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                      )
                    }
                  }

                  Spacer(modifier = Modifier.height(10.dp))

                  // Storage Advisory
                  Row(verticalAlignment = Alignment.Top) {
                    Icon(
                      imageVector = Icons.Default.Info,
                      contentDescription = null,
                      tint = Color(0xFF6366F1),
                      modifier = Modifier.size(18.dp).padding(top = 2.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                      Text(
                        text = "Storage Advisory",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                      )
                      Text(
                        text = product.storageInfo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                      )
                    }
                  }
                }
              }

              Spacer(modifier = Modifier.height(14.dp))

              // Drone Sky Corridor Flight Specification Banner
              Surface(
                shape = RoundedCornerShape(16.dp),
                color = DeepObsidian,
                modifier = Modifier.fillMaxWidth()
              ) {
                Row(
                  modifier = Modifier.padding(14.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Box(
                    modifier = Modifier
                      .size(38.dp)
                      .clip(CircleShape)
                      .background(SkyCorridorCyan.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                  ) {
                    Icon(
                      painter = painterResource(id = R.drawable.ic_drone),
                      contentDescription = null,
                      tint = SkyCorridorCyan,
                      modifier = Modifier.size(22.dp)
                    )
                  }
                  Spacer(modifier = Modifier.width(12.dp))
                  Column {
                    Text(
                      text = "Sky-Corridor Drone Dispatch • DX-204",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = SkyCorridorCyan
                    )
                    Text(
                      text = "Cruising at 42m altitude • 38 km/h airspeed • ETA ~8-10 mins",
                      style = MaterialTheme.typography.bodySmall,
                      color = PureWhite.copy(alpha = 0.9f),
                      fontSize = 11.sp
                    )
                    Text(
                      text = if (product.weightKg >= 2.0) "⚠️ Heavy Payload: Dynamic Drone Surcharge applies" else "✓ Eligible for 8-Min Fast Express Dispatch",
                      style = MaterialTheme.typography.labelSmall,
                      color = if (product.weightKg >= 2.0) ElectricOrange else Color(0xFF10B981),
                      fontWeight = FontWeight.Bold,
                      fontSize = 10.sp
                    )
                  }
                }
              }

              Spacer(modifier = Modifier.height(20.dp))

              // Bottom Sticky Add / Quantity Stepper Bar
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .navigationBarsPadding(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Column {
                  Text(
                    text = "Total Price",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Text(
                    text = product.formattedPrice,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                }

                if (cartQuantity == 0) {
                  Button(
                    onClick = onAddToCart,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GlossyPurple),
                    modifier = Modifier
                      .height(50.dp)
                      .testTag("dialog_add_to_cart_button")
                  ) {
                    Icon(
                      imageVector = Icons.Default.ShoppingBag,
                      contentDescription = null,
                      tint = PureWhite,
                      modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                      text = "Add to Drone Cart",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                      color = PureWhite
                    )
                  }
                } else {
                  // Interactive Stepper
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                      .clip(RoundedCornerShape(16.dp))
                      .background(GlossyPurple)
                      .padding(horizontal = 8.dp, vertical = 6.dp)
                  ) {
                    IconButton(
                      onClick = onDecrement,
                      modifier = Modifier.size(34.dp).testTag("dialog_decrement_button")
                    ) {
                      Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrease",
                        tint = PureWhite,
                        modifier = Modifier.size(18.dp)
                      )
                    }

                    Text(
                      text = "$cartQuantity in cart",
                      color = PureWhite,
                      fontWeight = FontWeight.Black,
                      fontSize = 14.sp,
                      modifier = Modifier.padding(horizontal = 12.dp)
                    )

                    IconButton(
                      onClick = onAddToCart,
                      modifier = Modifier.size(34.dp).testTag("dialog_increment_button")
                    ) {
                      Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase",
                        tint = PureWhite,
                        modifier = Modifier.size(18.dp)
                      )
                    }
                  }
                }
              }

              // Extra space for phone's navigation buttons
              Spacer(modifier = Modifier.height(24.dp))
              Spacer(modifier = Modifier.navigationBarsPadding())
            }
          }
        }
      }
    }
  }
}
