package com.example.preppilot.presentation.profile.setup.manual

import android.view.Surface
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.preppilot.R


@Composable
fun ManualCompanySelectionField(
    selectedCompanies: List<String>,
    onCompanyClick: (String) -> Unit,
    modifier: Modifier = Modifier
){
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 18.dp)
    ){
        Text(
            text = "Preferred Companies (Optional)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = true},
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                width = 1.dp,
                color =  MaterialTheme.colorScheme.outline.copy(alpha = 0.16f)
            )
        ){
            Box{
               Row(
                   modifier = Modifier
                       .fillMaxWidth()
                       .padding(horizontal = 14.dp, vertical = 12.dp),
                   verticalAlignment = Alignment.CenterVertically
               ){
                   if (selectedCompanies.isEmpty()){
                       Text(
                           text = "Select preferred companies",
                           modifier = Modifier.weight(1f),
                           style = MaterialTheme.typography.bodyMedium,
                           color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.70f)
                       )
                   } else {
                       FlowRow(
                           modifier = Modifier.weight(1f),
                           horizontalArrangement = Arrangement.spacedBy(8.dp),
                           verticalArrangement = Arrangement.spacedBy(8.dp)
                       ){
                           selectedCompanies.forEach { company ->
                               ManualCompanyChip(
                                   company = company,
                                   onRemove = { onCompanyClick(company) }
                               )
                           }
                       }
                   }
                   Icon(
                       imageVector = Icons.Rounded.KeyboardArrowDown,
                       contentDescription = null,
                       tint = MaterialTheme.colorScheme.onSurfaceVariant
                   )
               }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = {expanded = false},
                    modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                ) {
                    companyOptions.forEach { company ->
                        DropdownMenuItem(
                            text = {Text(company.name)},
                            leadingIcon = {
                               CompanyIcon(company = company)
                            },
                            onClick = {
                                onCompanyClick(company.name)
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ManualCompanyChip(
    company: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
){
    val companyInfo = companyOptions.firstOrNull {it.name == company}

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ){
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ){
            if (companyInfo != null){
                CompanyIcon(companyInfo)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = company,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Remove $company",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(15.dp)
                    .clickable(onClick = onRemove)
            )
        }
    }
}

@Composable
private fun CompanyIcon(
    company: CompanyOption,
    modifier: Modifier = Modifier
){
    if (company.icon != null) {
        Image(
            painter = painterResource(company.icon),
            contentDescription = null,
            modifier = modifier.size(18.dp)
        )
    } else {
        Icon(
            imageVector = Icons.Rounded.Business,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = modifier.size(18.dp)
        )
    }
}

@Composable
fun ManualRoleInfoCard(
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ){
            Icon(
                imageVector = Icons.Rounded.TrackChanges,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "We will customize questions and practice for your dream role.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 18.sp
            )

        }
    }
}

private data class CompanyOption(
    val name: String,
    val icon: Int? = null
)

private val companyOptions = listOf(
    CompanyOption("Google", R.drawable.ic_google),
    CompanyOption("Amazon", R.drawable.amazon),
    CompanyOption("Microsoft", R.drawable.microsoft),
    CompanyOption("Meta"),
    CompanyOption("Apple"),
    CompanyOption("Netflix"),
    CompanyOption("Adobe"),
    CompanyOption("Flipkart"),
    CompanyOption("Swiggy"),
    CompanyOption("Zomato"),
    CompanyOption("TCS"),
    CompanyOption("Infosys"),
    CompanyOption("Wipro"),
    CompanyOption("Accenture"),
    CompanyOption("Deloitte"),
    CompanyOption("Other")
)