package com.example.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.LocalLanguage
import com.example.core.localization.LocalNumeralStyle
import com.example.core.util.CurrencyFormatter
import com.example.core.util.DateUtils
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.LedgerTransactionEntity
import com.example.data.local.entity.ShopEntity
import com.example.data.repository.PurchaseLineItemInput
import com.example.presentation.components.FormDateSelectorRow
import com.example.presentation.components.FormErrorBanner
import com.example.presentation.components.FormFieldGroupCard
import com.example.presentation.components.FormModalSheet
import com.example.presentation.components.FormPrimaryButton
import com.example.presentation.components.FormSectionLabel
import com.example.presentation.components.FormSegmentedTwoWayToggle
import com.example.presentation.components.HeroAmountInputCard
import com.example.presentation.components.PaymentMethodSelector
import com.example.presentation.components.StyledFormTextField
import com.example.presentation.components.TransactionRowCard
import com.example.presentation.state.ShopWithBalance
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.PlusJakartaSansFont

@Composable
fun AddShopSheet(
    existing: ShopEntity? = null,
    onSave: (
        existingId: Long,
        name: String,
        owner: String,
        phone: String,
        address: String,
        category: String,
        openingPoisha: Long,
        notes: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalLanguage.current
    val finance = LocalFinanceColors.current
    val focusManager = LocalFocusManager.current
    val isBn = language == AppLanguage.BANGLA

    val categoryPresets = remember(isBn) {
        if (isBn) listOf("মুদি", "ফার্মেসি", "বাজার", "হার্ডওয়্যার", "বেকারি")
        else listOf("Grocery", "Pharmacy", "Market", "Hardware", "Bakery")
    }

    var name by rememberSaveable(existing) { mutableStateOf(existing?.name ?: "") }
    var owner by rememberSaveable(existing) { mutableStateOf(existing?.ownerName ?: "") }
    var phone by rememberSaveable(existing) { mutableStateOf(existing?.phone ?: "") }
    var address by rememberSaveable(existing) { mutableStateOf(existing?.address ?: "") }
    var shopCategory by rememberSaveable(existing) {
        val raw = existing?.shopCategory?.trim().orEmpty()
        mutableStateOf(
            when {
                raw.isBlank() || raw == "মুদি / Grocery" -> if (isBn) "মুদি" else "Grocery"
                else -> raw
            }
        )
    }
    var openingText by rememberSaveable(existing) {
        mutableStateOf(existing?.let { CurrencyFormatter.poishaToPlainInput(it.openingBalancePoisha) } ?: "")
    }
    var notes by rememberSaveable(existing) { mutableStateOf(existing?.notes ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf(false) }

    FormModalSheet(
        title = if (existing == null) strings.addShop else "${strings.edit}: ${existing.name}",
        subtitle = if (existing == null) {
            if (isBn) "দোকানের তথ্য ও পূর্বের বাকি যোগ করুন" else "Add shop details & any opening due"
        } else {
            if (isBn) "দোকানের তথ্য আপডেট করুন" else "Update shop profile details"
        },
        headerIcon = Icons.Filled.Storefront,
        accentColor = finance.payable,
        accentContainerColor = finance.payableContainer,
        onDismiss = onDismiss,
        footer = {
            FormPrimaryButton(
                text = strings.save,
                icon = Icons.Filled.Check,
                modifier = Modifier.testTag("save_shop_button"),
                onClick = {
                    if (name.isBlank()) {
                        nameError = true
                        errorMsg = strings.requiredFieldError
                        return@FormPrimaryButton
                    }
                    val opening = if (openingText.isBlank()) 0L else CurrencyFormatter.parseTakaToPoisha(openingText)
                    if (opening == null || opening < 0L) {
                        errorMsg = strings.invalidAmountError
                        return@FormPrimaryButton
                    }
                    onSave(
                        existing?.id ?: 0L,
                        name.trim(),
                        owner.trim(),
                        phone.trim(),
                        address.trim(),
                        shopCategory.trim(),
                        opening,
                        notes.trim()
                    )
                }
            )
        }
    ) {
        FormFieldGroupCard {
            FormSectionLabel(
                title = if (isBn) "দোকানের তথ্য" else "Shop Information",
                icon = Icons.Filled.Storefront
            )
            StyledFormTextField(
                value = name,
                onValueChange = { name = it; nameError = false; errorMsg = null },
                label = strings.shopName,
                leadingIcon = Icons.Filled.Storefront,
                isError = nameError,
                imeAction = ImeAction.Next,
                modifier = Modifier.testTag("shop_name_input")
            )
            StyledFormTextField(
                value = owner,
                onValueChange = { owner = it },
                label = strings.ownerName,
                leadingIcon = Icons.Filled.Person,
                imeAction = ImeAction.Next
            )
            StyledFormTextField(
                value = phone,
                onValueChange = { phone = it },
                label = strings.phoneNumber,
                leadingIcon = Icons.Filled.Phone,
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            )
            StyledFormTextField(
                value = address,
                onValueChange = { address = it },
                label = strings.address,
                leadingIcon = Icons.Filled.LocationOn,
                imeAction = ImeAction.Next
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormSectionLabel(title = strings.shopCategory, icon = Icons.Filled.Category)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categoryPresets) { preset ->
                    FilterChip(
                        selected = shopCategory.equals(preset, ignoreCase = true),
                        onClick = { shopCategory = preset },
                        label = { Text(preset) },
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
            StyledFormTextField(
                value = shopCategory,
                onValueChange = { shopCategory = it },
                label = strings.shopCategory,
                leadingIcon = Icons.Filled.Category,
                imeAction = ImeAction.Next
            )
        }

        HeroAmountInputCard(
            label = "${strings.openingBalance} (৳)",
            value = openingText,
            onValueChange = { openingText = it; errorMsg = null },
            accentColor = finance.payable,
            accentContainerColor = finance.payableContainer,
            accentBorderColor = finance.payableBorder
        )

        StyledFormTextField(
            value = notes,
            onValueChange = { notes = it },
            label = strings.notes,
            placeholder = if (isBn) "অতিরিক্ত কোনো তথ্য থাকলে লিখুন" else "Optional shop notes",
            leadingIcon = Icons.Filled.Description,
            singleLine = false,
            maxLines = 2,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
        )

        FormErrorBanner(message = errorMsg)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShopPurchaseSheet(
    shops: List<ShopWithBalance>,
    initialShopId: Long?,
    expenseCategories: List<CategoryEntity>,
    onSave: (
        shopId: Long,
        totalPoisha: Long,
        paidPoisha: Long,
        categoryId: Long?,
        paymentMethod: String,
        note: String,
        dateMillis: Long,
        items: List<PurchaseLineItemInput>
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalLanguage.current
    val numerals = LocalNumeralStyle.current
    val finance = LocalFinanceColors.current
    val focusManager = LocalFocusManager.current
    val isBn = language == AppLanguage.BANGLA

    var selectedShopId by rememberSaveable { mutableStateOf(initialShopId ?: shops.firstOrNull()?.shop?.id) }
    var selectedCategoryId by rememberSaveable { mutableStateOf<Long?>(null) }
    val resolvedCategoryId = selectedCategoryId?.takeIf { id -> expenseCategories.any { it.id == id } }
        ?: expenseCategories.firstOrNull { it.nameEn == "Grocery" }?.id
        ?: expenseCategories.firstOrNull()?.id
    var isItemized by rememberSaveable { mutableStateOf(false) }
    var quickAmountText by rememberSaveable { mutableStateOf("") }
    var paidAmountText by rememberSaveable { mutableStateOf("0") }
    var noteText by rememberSaveable { mutableStateOf("") }
    var paymentMethod by rememberSaveable { mutableStateOf("CASH") }
    var dateMillis by rememberSaveable { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    // Item-based entry fields
    val lineItems = remember { mutableStateListOf<PurchaseLineItemInput>() }
    var itemName by rememberSaveable { mutableStateOf("") }
    var itemQty by rememberSaveable { mutableStateOf("1") }
    var itemUnit by rememberSaveable { mutableStateOf(if (isBn) "কেজি" else "kg") }
    var itemUnitPrice by rememberSaveable { mutableStateOf("") }
    val unitPresets = remember(isBn) {
        if (isBn) listOf("কেজি", "গ্রাম", "লিটার", "পিস", "প্যাকেট")
        else listOf("kg", "g", "L", "pcs", "pack")
    }

    val computedTotalPoisha = if (isItemized) {
        lineItems.sumOf { it.lineTotalPoisha }
    } else {
        CurrencyFormatter.parseTakaToPoisha(quickAmountText) ?: 0L
    }
    val parsedPaidPoisha = CurrencyFormatter.parseTakaToPoisha(paidAmountText.ifBlank { "0" }) ?: 0L
    val remainingDuePoisha = (computedTotalPoisha - parsedPaidPoisha).coerceAtLeast(0L)

    FormModalSheet(
        title = strings.addPurchase,
        subtitle = if (isBn) "নগদ বা বাকি ক্রয়ের হিসাব যুক্ত করুন" else "Log cash or due shop purchase",
        headerIcon = Icons.Filled.ShoppingBag,
        accentColor = finance.payable,
        accentContainerColor = finance.payableContainer,
        onDismiss = onDismiss,
        footer = {
            FormPrimaryButton(
                text = strings.save,
                icon = Icons.Filled.Check,
                modifier = Modifier.testTag("save_shop_purchase_button"),
                onClick = {
                    val targetShopId = selectedShopId ?: run {
                        errorMsg = strings.requiredFieldError
                        return@FormPrimaryButton
                    }
                    if (computedTotalPoisha <= 0L) {
                        errorMsg = strings.invalidAmountError
                        return@FormPrimaryButton
                    }
                    val paid = CurrencyFormatter.parseTakaToPoisha(paidAmountText.ifBlank { "0" })
                    if (paid == null || paid < 0L) {
                        errorMsg = strings.invalidAmountError
                        return@FormPrimaryButton
                    }
                    if (paid > computedTotalPoisha) {
                        errorMsg = strings.paidExceedsTotalError
                        return@FormPrimaryButton
                    }
                    val defaultGroceryCat = expenseCategories.firstOrNull { it.nameEn == "Grocery" }?.id
                        ?: expenseCategories.firstOrNull()?.id
                    onSave(
                        targetShopId,
                        computedTotalPoisha,
                        paid,
                        resolvedCategoryId ?: defaultGroceryCat,
                        paymentMethod,
                        noteText.trim(),
                        dateMillis,
                        if (isItemized) lineItems.toList() else emptyList()
                    )
                }
            )
        }
    ) {
        if (shops.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormSectionLabel(title = strings.shopLabel, icon = Icons.Filled.Storefront)
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(shops, key = { it.shop.id }) { s ->
                        val selected = selectedShopId == s.shop.id
                        FilterChip(
                            selected = selected,
                            onClick = { selectedShopId = s.shop.id },
                            leadingIcon = {
                                Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            label = { Text(s.shop.name, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }

        if (expenseCategories.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormSectionLabel(title = strings.category, icon = Icons.Filled.Category)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(expenseCategories, key = { it.id }) { cat ->
                        val selected = resolvedCategoryId == cat.id
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategoryId = cat.id },
                            label = {
                                Text(
                                    if (isBn) cat.nameBn else cat.nameEn,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }

        // Method A (Quick Entry) vs Method B (Itemized)
        FormSegmentedTwoWayToggle(
            leftLabel = strings.quickEntry,
            rightLabel = strings.itemEntry,
            leftIcon = Icons.Filled.Bolt,
            rightIcon = Icons.AutoMirrored.Filled.ListAlt,
            isLeftSelected = !isItemized,
            onSelectLeft = { isItemized = false },
            onSelectRight = { isItemized = true }
        )

        if (!isItemized) {
            HeroAmountInputCard(
                label = strings.totalPrice,
                value = quickAmountText,
                onValueChange = { quickAmountText = it; errorMsg = null },
                accentColor = finance.payable,
                accentContainerColor = finance.payableContainer,
                accentBorderColor = finance.payableBorder,
                inputTestTag = "shop_quick_total_input",
                presets = remember { listOf(100L, 500L, 1000L, 2000L) }
            )
        } else {
            FormFieldGroupCard {
                FormSectionLabel(
                    title = if (isBn) "পণ্য যোগ করুন" else "Add Product Item",
                    icon = Icons.Filled.ReceiptLong
                )
                StyledFormTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = strings.productName,
                    placeholder = if (isBn) "যেমন: চাল, তেল, ডাল" else "e.g., Rice, Oil, Lentils",
                    imeAction = ImeAction.Next
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StyledFormTextField(
                        value = itemQty,
                        onValueChange = { itemQty = it },
                        label = strings.quantity,
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Next,
                        modifier = Modifier.weight(0.9f)
                    )
                    StyledFormTextField(
                        value = itemUnit,
                        onValueChange = { itemUnit = it },
                        label = strings.unit,
                        imeAction = ImeAction.Next,
                        modifier = Modifier.weight(0.9f)
                    )
                    StyledFormTextField(
                        value = itemUnitPrice,
                        onValueChange = { itemUnitPrice = it },
                        label = strings.unitPrice,
                        prefixText = "৳",
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                        modifier = Modifier.weight(1.2f)
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(unitPresets) { preset ->
                        FilterChip(
                            selected = itemUnit == preset,
                            onClick = { itemUnit = preset },
                            label = { Text(preset, style = MaterialTheme.typography.labelSmall) },
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
                FilledTonalButton(
                    onClick = {
                        val qtyMillis = CurrencyFormatter.parseQuantityToMillis(itemQty)
                        val unitPrice = CurrencyFormatter.parseTakaToPoisha(itemUnitPrice)
                        if (itemName.isBlank() || qtyMillis == null || unitPrice == null || unitPrice <= 0L) {
                            errorMsg = strings.invalidAmountError
                            return@FilledTonalButton
                        }
                        val lineTotal = CurrencyFormatter.calculateItemTotalPoisha(qtyMillis, unitPrice)
                        lineItems.add(
                            PurchaseLineItemInput(
                                productName = itemName.trim(),
                                quantityMillis = qtyMillis,
                                unit = itemUnit.trim().ifEmpty { "pcs" },
                                unitPricePoisha = unitPrice,
                                lineTotalPoisha = lineTotal
                            )
                        )
                        itemName = ""
                        itemQty = "1"
                        itemUnitPrice = ""
                        errorMsg = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.addItem, fontWeight = FontWeight.Bold)
                }
            }

            if (lineItems.isNotEmpty()) {
                FormFieldGroupCard(contentPadding = PaddingValues(12.dp)) {
                    lineItems.forEachIndexed { idx, line ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = line.productName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${CurrencyFormatter.formatQuantityMillis(line.quantityMillis, numerals)} ${line.unit} × ${
                                        CurrencyFormatter.formatPoisha(line.unitPricePoisha, numerals)
                                    }",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = CurrencyFormatter.formatPoisha(line.lineTotalPoisha, numerals),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = PlusJakartaSansFont,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                            IconButton(
                                onClick = { lineItems.remove(line) }
                            ) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = strings.delete,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        if (idx < lineItems.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        }
                    }
                }
            }
        }

        // Paid Amount + 1-tap Full Cash / All Due buttons
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormSectionLabel(
                title = strings.paidAmount,
                trailing = {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            onClick = {
                                paidAmountText = "0"
                                errorMsg = null
                            },
                            shape = RoundedCornerShape(50),
                            color = finance.payableContainer,
                            border = BorderStroke(1.dp, finance.payableBorder),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isBn) "পরে পরিশোধ" else "Pay Later",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = finance.payable,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                            }
                        }
                        if (computedTotalPoisha > 0L) {
                            Surface(
                                onClick = {
                                    paidAmountText = CurrencyFormatter.poishaToPlainInput(computedTotalPoisha)
                                    errorMsg = null
                                },
                                shape = RoundedCornerShape(50),
                                color = finance.incomeContainer,
                                border = BorderStroke(1.dp, finance.incomeBorder),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isBn) "সম্পূর্ণ নগদ" else "Paid Full",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = finance.income,
                                        modifier = Modifier.padding(horizontal = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            )
            StyledFormTextField(
                value = paidAmountText,
                onValueChange = { paidAmountText = it; errorMsg = null },
                label = strings.paidAmount,
                prefixText = "৳ ",
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next,
                modifier = Modifier.testTag("shop_paid_input")
            )
        }

        // High-Contrast 3-Column Live Breakdown Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = finance.payableContainer.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, finance.payableBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.totalPrice,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = CurrencyFormatter.formatPoisha(computedTotalPoisha, numerals),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFont,
                            fontWeight = FontWeight.Bold
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = strings.paidAmount,
                        style = MaterialTheme.typography.labelSmall,
                        color = finance.income
                    )
                    Text(
                        text = CurrencyFormatter.formatPoisha(parsedPaidPoisha, numerals),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFont,
                            fontWeight = FontWeight.Bold
                        ),
                        color = finance.income,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                    Text(
                        text = strings.remainingDue,
                        style = MaterialTheme.typography.labelSmall,
                        color = finance.payable
                    )
                    Text(
                        text = CurrencyFormatter.formatPoisha(remainingDuePoisha, numerals),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = PlusJakartaSansFont,
                            fontWeight = FontWeight.Bold
                        ),
                        color = finance.payable,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormSectionLabel(title = strings.date)
            FormDateSelectorRow(
                selectedDateMillis = dateMillis,
                onSelectDate = { picked -> if (picked != null) dateMillis = picked },
                onOpenDatePicker = { showDatePicker = true }
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormSectionLabel(title = strings.paymentMethod)
            PaymentMethodSelector(selected = paymentMethod, onSelect = { paymentMethod = it })
        }

        StyledFormTextField(
            value = noteText,
            onValueChange = { noteText = it },
            label = strings.description,
            placeholder = if (isBn) "ক্রয়ের নোট (ঐচ্ছিক)" else "Purchase note (optional)",
            leadingIcon = Icons.Filled.Description,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
        )

        FormErrorBanner(message = errorMsg)
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = DateUtils.toUtcPickerMillis(dateMillis))
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { dateMillis = DateUtils.fromUtcPickerMillis(it) }
                    showDatePicker = false
                }) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
            }
        ) { DatePicker(state = pickerState) }
    }
}

@Composable
fun ShopPaymentSheet(
    shopsWithDue: List<ShopWithBalance>,
    initialShop: ShopWithBalance?,
    onPay: (shopId: Long, paymentPoisha: Long, paymentMethod: String, note: String, dateMillis: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalLanguage.current
    val numerals = LocalNumeralStyle.current
    val finance = LocalFinanceColors.current
    val focusManager = LocalFocusManager.current
    val isBn = language == AppLanguage.BANGLA

    var selected by remember { mutableStateOf(initialShop ?: shopsWithDue.firstOrNull()) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("CASH") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val currentShop = selected
    val currentDue = currentShop?.balance?.outstandingDuePoisha ?: 0L

    FormModalSheet(
        title = strings.recordPayment,
        subtitle = if (isBn) "দোকানের বাকি টাকা পরিশোধ করুন" else "Pay down outstanding shop due",
        headerIcon = Icons.Filled.AccountBalanceWallet,
        accentColor = finance.income,
        accentContainerColor = finance.incomeContainer,
        onDismiss = onDismiss,
        footer = if (currentShop != null && currentDue > 0L) {
            {
                FormPrimaryButton(
                    text = strings.save,
                    icon = Icons.Filled.Check,
                    modifier = Modifier.testTag("confirm_shop_payment_button"),
                    onClick = {
                        val payPoisha = CurrencyFormatter.parseTakaToPoisha(amountText)
                        if (payPoisha == null || payPoisha <= 0L) {
                            errorMsg = strings.invalidAmountError
                            return@FormPrimaryButton
                        }
                        if (payPoisha > currentDue) {
                            errorMsg = strings.paymentExceedsDueError
                            return@FormPrimaryButton
                        }
                        onPay(currentShop.shop.id, payPoisha, paymentMethod, noteText.trim(), System.currentTimeMillis())
                    }
                )
            }
        } else null
    ) {
        if (shopsWithDue.isEmpty() && currentShop == null) {
            FormFieldGroupCard {
                Text(
                    text = "${strings.settled} — ${strings.noShopsYet}",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            if (initialShop == null && shopsWithDue.size > 1) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormSectionLabel(title = strings.shopLabel, icon = Icons.Filled.Storefront)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(shopsWithDue, key = { it.shop.id }) { s ->
                            FilterChip(
                                selected = selected?.shop?.id == s.shop.id,
                                onClick = {
                                    selected = s
                                    errorMsg = null
                                },
                                leadingIcon = {
                                    Icon(Icons.Filled.Storefront, contentDescription = null, modifier = Modifier.size(16.dp))
                                },
                                label = { Text(s.shop.name) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }
                }
            }

            if (currentShop != null) {
                Surface(
                    color = finance.payableContainer,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, finance.payableBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = currentShop.shop.name,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${strings.outstandingDue}: ${CurrencyFormatter.formatPoisha(currentDue, numerals)}",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = PlusJakartaSansFont,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = finance.payable
                            )
                        }
                        if (currentDue > 0L) {
                            Surface(
                                onClick = {
                                    amountText = CurrencyFormatter.poishaToPlainInput(currentDue)
                                    errorMsg = null
                                },
                                shape = RoundedCornerShape(50),
                                color = finance.payable
                            ) {
                                Text(
                                    text = if (isBn) "সম্পূর্ণ" else "Full",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }

                HeroAmountInputCard(
                    label = strings.amount,
                    value = amountText,
                    onValueChange = { amountText = it; errorMsg = null },
                    accentColor = finance.income,
                    accentContainerColor = finance.incomeContainer,
                    accentBorderColor = finance.incomeBorder,
                    isError = errorMsg != null,
                    inputTestTag = "shop_payment_amount_input",
                    trailingActionLabel = if (isBn) "সম্পূর্ণ" else "Full",
                    onTrailingAction = {
                        amountText = CurrencyFormatter.poishaToPlainInput(currentDue)
                        errorMsg = null
                    }
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    FormSectionLabel(title = strings.paymentMethod)
                    PaymentMethodSelector(selected = paymentMethod, onSelect = { paymentMethod = it })
                }

                StyledFormTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = strings.description,
                    placeholder = if (isBn) "পরিশোধের নোট (ঐচ্ছিক)" else "Payment note (optional)",
                    leadingIcon = Icons.Filled.Description,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                )

                FormErrorBanner(message = errorMsg)
            }
        }
    }
}

@Composable
fun ShopStatementSheet(
    shopWithBalance: ShopWithBalance,
    allTransactions: List<LedgerTransactionEntity>,
    onEditShop: () -> Unit,
    onAddPurchase: () -> Unit,
    onRecordPayment: () -> Unit,
    onTransactionClick: (LedgerTransactionEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val numerals = LocalNumeralStyle.current
    val finance = LocalFinanceColors.current
    val isBn = LocalLanguage.current == AppLanguage.BANGLA

    val shopTxs = remember(allTransactions, shopWithBalance.shop.id) {
        allTransactions.filter { it.shopId == shopWithBalance.shop.id }
    }
    val hasDue = shopWithBalance.balance.outstandingDuePoisha > 0L

    FormModalSheet(
        title = shopWithBalance.shop.name,
        subtitle = strings.shopStatement,
        headerIcon = Icons.Filled.Storefront,
        accentColor = if (hasDue) finance.payable else finance.income,
        accentContainerColor = if (hasDue) finance.payableContainer else finance.incomeContainer,
        headerTrailing = {
            IconButton(onClick = onEditShop) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = strings.edit,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        onDismiss = onDismiss,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onAddPurchase,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.addPurchase, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                FormPrimaryButton(
                    text = strings.recordPayment,
                    icon = Icons.Filled.AccountBalanceWallet,
                    enabled = hasDue,
                    onClick = onRecordPayment,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    ) {
        FormFieldGroupCard(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            StatementRow(strings.openingBalance, shopWithBalance.balance.openingBalancePoisha, numerals)
            StatementRow(strings.addPurchase, shopWithBalance.balance.totalPurchasedPoisha, numerals)
            StatementRow(
                strings.recordPayment,
                shopWithBalance.balance.totalPaidAtPurchasePoisha + shopWithBalance.balance.totalDuePaymentsPoisha,
                numerals
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.outstandingDue, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (hasDue) finance.payableContainer else finance.incomeContainer
                ) {
                    Text(
                        text = CurrencyFormatter.formatPoisha(shopWithBalance.balance.outstandingDuePoisha, numerals),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = PlusJakartaSansFont,
                            fontWeight = FontWeight.Bold
                        ),
                        color = if (hasDue) finance.payable else finance.income,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        FormSectionLabel(
            title = if (isBn) "লেনদেনের তালিকা (${CurrencyFormatter.toLocalizedDigits(shopTxs.size.toString(), numerals)})"
            else "Transactions (${shopTxs.size})",
            icon = Icons.Filled.ReceiptLong
        )

        if (shopTxs.isEmpty()) {
            FormFieldGroupCard {
                Text(
                    text = if (isBn) "এই দোকানে এখনো কোনো লেনদেন নেই।" else "No transactions recorded for this shop yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                shopTxs.forEach { tx ->
                    TransactionRowCard(
                        tx = tx,
                        category = null,
                        shop = shopWithBalance.shop,
                        onClick = { onTransactionClick(tx) }
                    )
                }
            }
        }
    }
}

@Composable
private fun StatementRow(label: String, poisha: Long, numerals: com.example.core.localization.NumeralStyle) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            CurrencyFormatter.formatPoisha(poisha, numerals),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = PlusJakartaSansFont,
                fontWeight = FontWeight.SemiBold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
