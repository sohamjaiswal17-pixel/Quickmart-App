package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.data.model.Product
import com.example.ui.BottomNavTab
import com.example.ui.QuickMartViewModel
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricOrange
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.GlossyDarkHeaderGradient
import com.example.ui.theme.GlossyHeaderGradient
import com.example.ui.theme.GlossyPurple
import com.example.ui.theme.GlossyPurpleContrast
import com.example.ui.theme.GlossyPurpleSurface
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface

@Composable
fun WishlistScreen(
  viewModel: QuickMartViewModel,
  onProductClick: (Product) -> Unit,
  modifier: Modifier = Modifier
) {
  val wishlistProducts by viewModel.wishlistProducts.collectAsStateWithLifecycle()
  val cartState by viewModel.cartState.collectAsStateWithLifecycle()
  val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

  Surface(
    modifier = modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.background
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Header Section in Multi-depth Glossy Purple or Dark Header
      Surface(
        modifier = Modifier
          .fillMaxWidth()
          .background(if (isDarkMode) GlossyDarkHeaderGradient else GlossyHeaderGradient),
        color = Color.Transparent
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column {
              Text(
                text = "My Wishlist",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Black,
                color = PureWhite
              )
              Text(
                text = "${wishlistProducts.size} saved favorites for instant drone dispatch",
                style = MaterialTheme.typography.bodySmall,
                color = PureWhite.copy(alpha = 0.85f)
              )
            }
            Box(
              modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(PureWhite.copy(alpha = 0.2f)),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Wishlist",
                tint = PureWhite,
                modifier = Modifier.size(24.dp)
              )
            }
          }
        }
      }

      if (wishlistProducts.isEmpty()) {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
          contentAlignment = Alignment.Center
        ) {
          Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
          ) {
            Box(
              modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(GlossyPurpleSurface),
              contentAlignment = Alignment.Center
            ) {
              Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = null,
                tint = GlossyPurple,
                modifier = Modifier.size(40.dp)
              )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
              text = "Your Wishlist is Empty",
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = DeepObsidian
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = "Tap the heart icon on any grocery item to save it for rapid sky corridor reorders.",
              style = MaterialTheme.typography.bodyMedium,
              color = Color(0xFF64748B),
              textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
              onClick = { viewModel.setBottomTab(BottomNavTab.HOME) },
              colors = ButtonDefaults.buttonColors(containerColor = GlossyPurple),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier.height(48.dp)
            ) {
              Icon(imageVector = Icons.Default.ShoppingBag, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(8.dp))
              Text("Explore 300+ Groceries", fontWeight = FontWeight.Bold, color = PureWhite)
            }
          }
        }
      } else {
        LazyVerticalGrid(
          columns = GridCells.Fixed(1),
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 90.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.fillMaxSize()
        ) {
          items(wishlistProducts, key = { it.id }) { product ->
            val inCart = cartState.items.find { it.product.id == product.id }?.quantity ?: 0

            WishlistItemCard(
              product = product,
              cartQuantity = inCart,
              onMoveToCart = { viewModel.moveToCart(product) },
              onRemove = { viewModel.removeFromWishlist(product.id) },
              onClick = { onProductClick(product) }
            )
          }
        }
      }
    }
  }
}

@Composable
fun WishlistItemCard(
  product: Product,
  cartQuantity: Int,
  onMoveToCart: () -> Unit,
  onRemove: () -> Unit,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(20.dp))
      .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
      .clickable(onClick = onClick)
      .testTag("wishlist_card_${product.id}"),
    color = PureWhite,
    shadowElevation = 2.dp
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
      ) {
        // Thumbnail image
        Box(
          modifier = Modifier
            .size(90.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFFF8FAFC))
        ) {
          AsyncImage(
            model = product.imageUrl,
            contentDescription = product.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )

          // Micro-weight badge
          Box(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(4.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(DeepObsidian.copy(alpha = 0.85f))
              .padding(horizontal = 5.dp, vertical = 2.dp)
          ) {
            Text(
              text = product.formattedWeight,
              style = MaterialTheme.typography.labelSmall,
              color = PureWhite,
              fontWeight = FontWeight.Bold,
              fontSize = 9.sp
            )
          }

          if (product.discountPercent > 0) {
            Box(
              modifier = Modifier
                .align(Alignment.TopStart)
                .padding(4.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(ElectricOrange)
                .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
              Text(
                text = "${product.discountPercent}% OFF",
                style = MaterialTheme.typography.labelSmall,
                color = PureWhite,
                fontWeight = FontWeight.Black,
                fontSize = 9.sp
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(14.dp))

        // Product Details
        Column(modifier = Modifier.weight(1f)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = product.category,
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF64748B),
              fontSize = 11.sp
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
                color = DeepObsidian
              )
            }
          }

          Spacer(modifier = Modifier.height(2.dp))

          Text(
            text = product.name,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = DeepObsidian,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )

          Spacer(modifier = Modifier.height(2.dp))

          Text(
            text = product.unitLabel,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF64748B),
            fontSize = 11.sp
          )

          Spacer(modifier = Modifier.height(6.dp))

          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = product.formattedPrice,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Black,
              color = DeepObsidian
            )
            if (product.originalPrice > product.price) {
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = product.formattedOriginalPrice,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF94A3B8),
                textDecoration = TextDecoration.LineThrough,
                fontSize = 11.sp
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(12.dp))

      // Working "Remove" and "Move to Cart" action buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = onRemove,
          colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1f)
            .height(42.dp)
            .testTag("wishlist_remove_${product.id}")
        ) {
          Icon(
            imageVector = Icons.Default.DeleteOutline,
            contentDescription = "Remove",
            modifier = Modifier.size(16.dp),
            tint = ErrorRed
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Remove",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = ErrorRed
          )
        }

        Button(
          onClick = onMoveToCart,
          colors = ButtonDefaults.buttonColors(containerColor = GlossyPurple),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .weight(1.3f)
            .height(42.dp)
            .testTag("wishlist_move_cart_${product.id}")
        ) {
          Icon(
            imageVector = Icons.Default.ShoppingBag,
            contentDescription = "Move to Cart",
            tint = PureWhite,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (cartQuantity > 0) "In Cart ($cartQuantity) • Add More" else "Move to Cart",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = PureWhite
          )
        }
      }
    }
  }
}
