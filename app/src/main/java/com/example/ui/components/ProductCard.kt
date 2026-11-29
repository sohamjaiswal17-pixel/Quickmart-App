package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.model.Product
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricOrange
import com.example.ui.theme.ElectricOrangeSurface
import com.example.ui.theme.GlossyPurple
import com.example.ui.theme.GlossyPurpleSurface
import com.example.ui.theme.PureWhite

@Composable
fun ProductCard(
  product: Product,
  cartQuantity: Int,
  onAddToCart: () -> Unit,
  onDecrement: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  isWishlisted: Boolean = false,
  onToggleWishlist: () -> Unit = {},
  onIncrement: () -> Unit = onAddToCart
) {
  val surfaceColor = MaterialTheme.colorScheme.surface
  val outlineColor = MaterialTheme.colorScheme.outline
  val onSurfaceColor = MaterialTheme.colorScheme.onSurface
  val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant
  val isDarkSurface = surfaceColor != PureWhite

  Surface(
    modifier = modifier
      .clip(RoundedCornerShape(20.dp))
      .border(1.dp, outlineColor, RoundedCornerShape(20.dp))
      .clickable(onClick = onClick)
      .testTag("product_card_${product.id}"),
    color = surfaceColor,
    shadowElevation = if (isDarkSurface) 0.dp else 2.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(10.dp)
    ) {
      // Top image with discount and wishlist badges
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(132.dp)
          .clip(RoundedCornerShape(16.dp))
          .background(if (isDarkSurface) Color(0xFF060609) else Color(0xFFF8FAFC))
      ) {
        AsyncImage(
          model = product.imageUrl,
          contentDescription = product.name,
          contentScale = ContentScale.Crop,
          modifier = Modifier.fillMaxWidth().height(132.dp)
        )

        // Micro-weight tag (e.g. 250g, 100g)
        Box(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(6.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(DeepObsidian.copy(alpha = 0.82f))
            .padding(horizontal = 7.dp, vertical = 3.dp)
        ) {
          Text(
            text = product.formattedWeight,
            style = MaterialTheme.typography.labelSmall,
            color = PureWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp
          )
        }

        // Electric Orange Discount Tag ("20% OFF")
        if (product.discountPercent > 0) {
          Box(
            modifier = Modifier
              .align(Alignment.TopStart)
              .padding(6.dp)
              .clip(RoundedCornerShape(8.dp))
              .background(ElectricOrange)
              .padding(horizontal = 7.dp, vertical = 3.dp)
          ) {
            Text(
              text = "${product.discountPercent}% OFF",
              style = MaterialTheme.typography.labelSmall,
              color = PureWhite,
              fontWeight = FontWeight.Black,
              fontSize = 10.sp
            )
          }
        }

        // Heart Icon (Wishlist toggle)
        Box(
          modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(6.dp)
            .size(32.dp)
            .clip(CircleShape)
            .background(if (isDarkSurface) Color(0xFF14141E) else PureWhite.copy(alpha = 0.92f))
            .clickable(onClick = onToggleWishlist)
            .testTag("wishlist_button_${product.id}"),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isWishlisted) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
            contentDescription = "Save to Wishlist",
            tint = if (isWishlisted) ElectricOrange else Color(0xFF94A3B8),
            modifier = Modifier.size(18.dp)
          )
        }

        // Out of Stock Overlay if unavailable
        if (!product.inStock) {
          Box(
            modifier = Modifier
              .align(Alignment.BottomCenter)
              .fillMaxWidth()
              .background(if (isDarkSurface) Color(0xFF181822) else DeepObsidian)
              .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = "OUT OF STOCK",
              style = MaterialTheme.typography.labelSmall,
              color = PureWhite,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 10.sp,
              letterSpacing = 0.5.sp
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(10.dp))

      // Category & Rating
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = product.category,
          style = MaterialTheme.typography.labelSmall,
          color = onSurfaceVariant,
          fontSize = 11.sp,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Star,
            contentDescription = null,
            tint = Color(0xFFF59E0B),
            modifier = Modifier.size(13.dp)
          )
          Spacer(modifier = Modifier.width(2.dp))
          Text(
            text = "${product.rating}",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = onSurfaceColor
          )
        }
      }

      Spacer(modifier = Modifier.height(4.dp))

      // Product Title
      Text(
        text = product.name,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = FontWeight.Bold,
        color = onSurfaceColor,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        lineHeight = 18.sp,
        modifier = Modifier.height(36.dp)
      )

      Spacer(modifier = Modifier.height(2.dp))

      // Unit label / subtitle
      Text(
        text = product.unitLabel,
        style = MaterialTheme.typography.bodySmall,
        color = onSurfaceVariant,
        fontSize = 11.sp
      )

      Spacer(modifier = Modifier.height(8.dp))

      // Price and Glossy Purple [+] Stepper Button
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = product.formattedPrice,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Black,
            color = onSurfaceColor
          )
          if (product.originalPrice > product.price) {
            Text(
              text = product.formattedOriginalPrice,
              style = MaterialTheme.typography.labelSmall,
              color = onSurfaceVariant,
              textDecoration = TextDecoration.LineThrough,
              fontSize = 11.sp
            )
          }
        }

        if (!product.inStock) {
          Box(
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .background(Color(0xFFF1F5F9))
              .padding(horizontal = 8.dp, vertical = 6.dp)
          ) {
            Text(
              text = "Notify",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF64748B),
              fontWeight = FontWeight.SemiBold
            )
          }
        } else if (cartQuantity == 0) {
          // Glossy Purple [+] Button
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = GlossyPurple,
            shadowElevation = 2.dp,
            modifier = Modifier
              .size(38.dp)
              .clip(RoundedCornerShape(12.dp))
              .clickable(onClick = onAddToCart)
              .testTag("add_button_${product.id}")
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add to cart",
                tint = PureWhite,
                modifier = Modifier.size(20.dp)
              )
            }
          }
        } else {
          // Glossy Purple [- 1 +] Stepper
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clip(RoundedCornerShape(12.dp))
              .background(GlossyPurple)
              .padding(horizontal = 4.dp, vertical = 2.dp)
          ) {
            IconButton(
              onClick = onDecrement,
              modifier = Modifier.size(28.dp).testTag("decrement_${product.id}")
            ) {
              Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = "Decrease",
                tint = PureWhite,
                modifier = Modifier.size(15.dp)
              )
            }
            Text(
              text = "$cartQuantity",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Black,
              color = PureWhite,
              modifier = Modifier.padding(horizontal = 6.dp)
            )
            IconButton(
              onClick = onIncrement,
              modifier = Modifier.size(28.dp).testTag("increment_${product.id}")
            ) {
              Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Increase",
                tint = PureWhite,
                modifier = Modifier.size(15.dp)
              )
            }
          }
        }
      }
    }
  }
}
