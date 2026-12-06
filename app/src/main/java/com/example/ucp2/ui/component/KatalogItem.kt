package com.example.ucp2.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import com.example.ucp2.R
import com.example.ucp2.data.model.Katalog
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(value: Int): String =
    NumberFormat.getCurrencyInstance(Locale("id", "ID")).format(value)

@Composable
fun KatalogItem(katalog: Katalog, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(dimensionResource(R.dimen.card_corner_radius)),
        elevation = CardDefaults.cardElevation(dimensionResource(R.dimen.card_elevation))
    ) {
        Column(Modifier.padding(dimensionResource(R.dimen.space_md))) {
            Text(katalog.nama, style = MaterialTheme.typography.titleMedium)
            Text(katalog.jenis, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(dimensionResource(R.dimen.space_xs)))
            Text(
                formatRupiah(katalog.harga),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
