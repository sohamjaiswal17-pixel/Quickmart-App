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
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Egg
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.RiceBowl
import androidx.compose.material.icons.filled.Sanitizer
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.QuickMartViewModel
import com.example.ui.theme.CardBorder
import com.example.ui.theme.DeepObsidian
import com.example.ui.theme.ElectricOrange
import com.example.ui.theme.GlossyPurple
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SoftSurface

data class CategoryItemInfo(
  val name: String,
  val subtitle: String,
  val icon: androidx.compose.ui.graphics.vector.ImageVector,
  val accentColor: Color,
  val itemCount: Int
)

@Composable
fun CategoriesScreen(
  viewModel: QuickMartViewModel,
  onCategorySelected: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val categoryData = listOf(
    CategoryItemInfo("Fresh Sabzi & Fruits", "Tamatar, Aloo, Pyaz, Kela, Apples", Icons.Default.Spa, Color(0xFF10B981), 42),
    CategoryItemInfo("Dairy, Dahi & Paneer", "Amul Taaza, Butter, Paneer, Curd", Icons.Default.Egg, GlossyPurple, 42),
    CategoryItemInfo("Emergency Pharmacy & Medical Essentials", "Crocin 650, Band-Aid, Dettol, Moov, ORS, Digene", Icons.Default.MedicalServices, Color(0xFFEF4444), 8),
    CategoryItemInfo("Electronics & Tech Accessories", "Type-C 65W Cables, 33W GaN, Earbuds, Powerbank", Icons.Default.Headphones, Color(0xFF2563EB), 6),
    CategoryItemInfo("Quick Emergency Gadgets & Tools", "Duracell AA/AAA, Duct Tape, Precision Kit, LED Torch", Icons.Default.Build, Color(0xFFEA580C), 6),
    CategoryItemInfo("Atta, Rice, Dal & Oils", "Aashirvaad, Fortune, Tata Salt", Icons.Default.RiceBowl, ElectricOrange, 42),
    CategoryItemInfo("Munchies & Namkeen", "Haldiram's Bhujia, Lay's, Kurkure", Icons.Default.LunchDining, Color(0xFFF59E0B), 42),
    CategoryItemInfo("Chai, Coffee & Cold Drinks", "Tata Tea, Nescafé, Thums Up", Icons.Default.LocalDrink, Color(0xFF8B5CF6), 42),
    CategoryItemInfo("Instant Noodles & Meals", "Maggi 2-Min, YiPPee, Pav Bhaji", Icons.Default.Fastfood, Color(0xFFEC4899), 42),
    CategoryItemInfo("Mithai & Chocolates", "Dairy Milk Silk, Gulab Jamun", Icons.Default.LocalCafe, Color(0xFFD97706), 42),
    CategoryItemInfo("Cleaning & Essentials", "Dettol, Surf Excel, Colgate", Icons.Default.Sanitizer, Color(0xFF06B6D4), 42)
  )

  Surface(
    modifier = modifier.fillMaxSize(),
    color = MaterialTheme.colorScheme.background
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Browse Multi-Category Aisles",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.onSurface
          )
          Text(
            text = "11 Multi-Categories • Drone Dispatch in Seconds",
            style = MaterialTheme.typography.bodySmall,
            color = ElectricOrange,
            fontWeight = FontWeight.Bold
          )
        }

        Box(
          modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(GlossyPurple),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            painter = painterResource(id = R.drawable.ic_drone),
            contentDescription = "Drone dispatch",
            tint = PureWhite,
            modifier = Modifier.size(24.dp)
          )
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      LazyVerticalGrid(
        columns = GridCells.Fixed(1),
        contentPadding = PaddingValues(bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
      ) {
        items(categoryData) { cat ->
          Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = androidx.compose.foundation.BorderStroke(1.5.dp, cat.accentColor.copy(alpha = 0.35f)),
            shadowElevation = 2.dp,
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(16.dp))
              .clickable {
                viewModel.selectCategory(cat.name)
                onCategorySelected(cat.name)
              }
              .testTag("category_card_${cat.name.lowercase().replace(" ", "_")}")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Box(
                modifier = Modifier
                  .size(52.dp)
                  .clip(CircleShape)
                  .background(cat.accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
              ) {
                Icon(
                  imageVector = cat.icon,
                  contentDescription = cat.name,
                  tint = cat.accentColor,
                  modifier = Modifier.size(28.dp)
                )
              }

              Spacer(modifier = Modifier.width(14.dp))

              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = cat.name,
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = DeepObsidian
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                  text = cat.subtitle,
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFF64748B),
                  maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "⚡ ${cat.itemCount} Items • 8-Min Drone Flight",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = cat.accentColor
                )
              }

              Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = Color(0xFF94A3B8),
                modifier = Modifier.size(22.dp)
              )
            }
          }
        }
      }
    }
  }
}
