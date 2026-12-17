package com.example.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HistoryEdu
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.LocalLanguage
import com.example.core.localization.LocalNumeralStyle
import com.example.core.util.CurrencyFormatter
import com.example.core.util.DateUtils
import com.example.data.local.entity.CategoryEntity
import com.example.data.local.entity.LedgerTransactionEntity
import com.example.data.local.entity.TransactionItemEntity
import com.example.domain.accounting.LedgerTransactionType
import com.example.presentation.components.FormDateSelectorRow
import com.example.presentation.components.FormDestructiveOutlinedButton
import com.example.presentation.components.FormErrorBanner
import com.example.presentation.components.FormFieldGroupCard
import com.example.presentation.components.FormModalSheet
import com.example.presentation.components.FormPrimaryButton
import com.example.presentation.components.FormSectionLabel
import com.example.presentation.components.FormSegmentedTwoWayToggle
import com.example.presentation.components.HeroAmountInputCard
import com.example.presentation.components.PaymentMethodSelector
import com.example.presentation.components.StyledFormTextField
import com.example.presentation.components.iconForKey
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.PlusJakartaSansFont
import kotlinx.coroutines.flow.Flow

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun IncomeExpenseEntrySheet(
    initialType: LedgerTransactionType,
    categories: List<CategoryEntity>,
    onSave: (
        type: LedgerTransactionType,
        amountPoisha: Long,
        categoryId: Long?,
        paymentMethod: String,
        note: String,
        dateMillis: Long
    ) -> Unit,
    onAddCustomCategory: (nameBn: String, nameEn: String, type: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalLanguage.current
    val finance = LocalFinanceColors.current
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val isBn = language == AppLanguage.BANGLA

    var selectedType by remember { mutableStateOf(initialType) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("CASH") }
    var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    val filteredCategories = remember(categories, selectedType) {
        categories.filter { it.type == selectedType.name }
    }
    var selectedCategoryId by remember(selectedType, filteredCategories) {
        mutableStateOf(filteredCategories.firstOrNull()?.id)
    }

    val isIncome = selectedType == LedgerTransactionType.INCOME
    val accentColor = if (isIncome) finance.income else finance.expense
    val accentContainer = if (isIncome) finance.incomeContainer else finance.expenseContainer
    val accentBorder = if (isIncome) finance.incomeBorder else finance.expenseBorder
    val ctaBg = if (finance.isDark) {
        if (isIncome) Color(0xFF137A4D) else Color(0xFFC43434)
    } else accentColor

    FormModalSheet(
        title = if (isIncome) strings.addIncome else strings.addExpense,
        subtitle = if (isIncome) {
            if (isBn) "নতুন আয়ের হিসাব খাতায় যোগ করুন" else "Record a new income entry"
        } else {
            if (isBn) "নতুন খরচের হিসাব খাতায় যোগ করুন" else "Record a new expense entry"
        },
        headerIcon = if (isIncome) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
        accentColor = accentColor,
        accentContainerColor = accentContainer,
        onDismiss = onDismiss,
        footer = {
            FormPrimaryButton(
                text = strings.save,
                icon = Icons.Filled.Check,
                containerColor = ctaBg,
                contentColor = Color.White,
                modifier = Modifier.testTag("tx_save_button"),
                onClick = {
                    val poisha = CurrencyFormatter.parseTakaToPoisha(amountText)
                    if (poisha == null || poisha <= 0L) {
                        errorText = strings.invalidAmountError
                        return@FormPrimaryButton
                    }
                    onSave(selectedType, poisha, selectedCategoryId, paymentMethod, noteText.trim(), dateMillis)
                }
            )
        }
    ) {
        FormSegmentedTwoWayToggle(
            leftLabel = strings.expenseLabel,
            rightLabel = strings.incomeLabel,
            leftIcon = Icons.Filled.ArrowUpward,
            rightIcon = Icons.Filled.ArrowDownward,
            isLeftSelected = !isIncome,
            onSelectLeft = { selectedType = LedgerTransactionType.EXPENSE },
            onSelectRight = { selectedType = LedgerTransactionType.INCOME },
            leftActiveColor = if (finance.isDark) Color(0xFFC43434) else finance.expense,
            leftActiveContentColor = Color.White,
            rightActiveColor = if (finance.isDark) Color(0xFF137A4D) else finance.income,
            rightActiveContentColor = Color.White
        )

        HeroAmountInputCard(
            label = strings.amount,
            value = amountText,
            onValueChange = {
                amountText = it
                errorText = null
            },
            accentColor = accentColor,
            accentContainerColor = accentContainer,
            accentBorderColor = accentBorder,
            isError = errorText != null,
            inputTestTag = "tx_amount_input",
            presets = remember { listOf(100L, 500L, 1000L, 2000L, 5000L) }
        )

        FormErrorBanner(message = errorText)

        // Category Selection
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormSectionLabel(
                title = strings.category,
                icon = Icons.Filled.Category,
                trailing = {
                    Surface(
                        onClick = { showAddCategoryDialog = true },
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.Add,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = strings.addCustomCategory,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                filteredCategories.forEach { cat ->
                    val selected = selectedCategoryId == cat.id
                    val label = if (isBn) cat.nameBn else cat.nameEn
                    FilterChip(
                        selected = selected,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedCategoryId = cat.id
                        },
                        label = {
                            Text(
                                text = label,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = iconForKey(cat.iconKey),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentContainer,
                            selectedLabelColor = accentColor,
                            selectedLeadingIconColor = accentColor
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            selectedBorderColor = accentBorder,
                            selectedBorderWidth = 1.2.dp
                        )
                    )
                }
            }
        }

        // Payment Method
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormSectionLabel(title = strings.paymentMethod)
            PaymentMethodSelector(selected = paymentMethod, onSelect = { paymentMethod = it })
        }

        // Date Picker Row
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormSectionLabel(title = strings.date)
            FormDateSelectorRow(
                selectedDateMillis = dateMillis,
                onSelectDate = { picked -> if (picked != null) dateMillis = picked },
                onOpenDatePicker = { showDatePicker = true }
            )
        }

        // Note Input
        StyledFormTextField(
            value = noteText,
            onValueChange = { noteText = it },
            label = strings.description,
            placeholder = if (isBn) "যেকোনো নোট বা বিবরণ লিখুন (ঐচ্ছিক)" else "Add a short note (optional)",
            leadingIcon = Icons.Filled.Description,
            singleLine = false,
            maxLines = 3,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            modifier = Modifier.testTag("tx_note_input")
        )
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
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showAddCategoryDialog) {
        AddCategoryDialog(
            type = selectedType.name,
            onConfirm = { bn, en ->
                onAddCustomCategory(bn, en, selectedType.name)
                showAddCategoryDialog = false
            },
            onDismiss = { showAddCategoryDialog = false }
        )
    }
}

@Composable
fun AddCategoryDialog(
    type: String,
    onConfirm: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val finance = LocalFinanceColors.current
    val focusManager = LocalFocusManager.current
    val isBn = LocalLanguage.current == AppLanguage.BANGLA
    val isIncome = type == "INCOME"
    val accent = if (isIncome) finance.income else finance.expense
    val accentBg = if (isIncome) finance.incomeContainer else finance.expenseContainer

    var nameBn by remember { mutableStateOf("") }
    var nameEn by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        icon = {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Category,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(strings.addCustomCategory, fontWeight = FontWeight.Bold)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accentBg
                ) {
                    Text(
                        text = if (isIncome) strings.incomeLabel else strings.expenseLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                StyledFormTextField(
                    value = nameBn,
                    onValueChange = { nameBn = it },
                    label = if (isBn) "বাংলা নাম" else "Bangla Name",
                    leadingIcon = Icons.Filled.Translate,
                    imeAction = ImeAction.Next
                )
                StyledFormTextField(
                    value = nameEn,
                    onValueChange = { nameEn = it },
                    label = if (isBn) "ইংরেজি নাম" else "English Name",
                    leadingIcon = Icons.Filled.Category,
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                )
            }
        },
        confirmButton = {
            Button(
                enabled = nameBn.isNotBlank() || nameEn.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                onClick = { onConfirm(nameBn.trim(), nameEn.trim()) }
            ) { Text(strings.save, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TransactionDetailEditSheet(
    tx: LedgerTransactionEntity,
    itemsFlow: Flow<List<TransactionItemEntity>>,
    categories: List<CategoryEntity>,
    onUpdate: (
        newTotalPoisha: Long,
        newPaidPoisha: Long,
        newNote: String,
        newCategoryId: Long?,
        newPaymentMethod: String,
        newDate: Long,
        reason: String
    ) -> Unit,
    onDelete: (reason: String) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalLanguage.current
    val numerals = LocalNumeralStyle.current
    val finance = LocalFinanceColors.current
    val focusManager = LocalFocusManager.current
    val isBn = language == AppLanguage.BANGLA

    val lineItems by itemsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val txType = LedgerTransactionType.valueOf(tx.type)
    val isIncomeLike = txType == LedgerTransactionType.INCOME || txType == LedgerTransactionType.LENDING_REPAYMENT
    val accent = if (isIncomeLike) finance.income else if (txType == LedgerTransactionType.SHOP_PURCHASE) finance.payable else finance.expense
    val accentBg = if (isIncomeLike) finance.incomeContainer else if (txType == LedgerTransactionType.SHOP_PURCHASE) finance.payableContainer else finance.expenseContainer

    var totalText by remember { mutableStateOf(CurrencyFormatter.poishaToPlainInput(tx.totalAmountPoisha)) }
    var paidText by remember { mutableStateOf(CurrencyFormatter.poishaToPlainInput(tx.paidAmountPoisha)) }
    var noteText by remember { mutableStateOf(tx.note) }
    var reasonText by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf(tx.paymentMethod) }
    var selectedCategoryId by remember { mutableStateOf(tx.categoryId) }
    var selectedDateMillis by remember { mutableLongStateOf(tx.transactionDate) }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    val matchingCategories = remember(categories, txType) {
        when (txType) {
            LedgerTransactionType.INCOME -> categories.filter { it.type == "INCOME" }
            LedgerTransactionType.EXPENSE, LedgerTransactionType.SHOP_PURCHASE -> categories.filter { it.type == "EXPENSE" }
            else -> emptyList()
        }
    }

    val parsedTotal = CurrencyFormatter.parseTakaToPoisha(totalText) ?: 0L
    val parsedPaid = CurrencyFormatter.parseTakaToPoisha(paidText.ifBlank { "0" }) ?: 0L
    val computedDue = (parsedTotal - parsedPaid).coerceAtLeast(0L)

    FormModalSheet(
        title = strings.editTransaction,
        subtitle = if (isBn) "হিসাব সংশোধন বা মুছে ফেলুন" else "Modify or delete this record",
        headerIcon = Icons.Filled.Edit,
        accentColor = accent,
        accentContainerColor = accentBg,
        onDismiss = onDismiss,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FormDestructiveOutlinedButton(
                    text = strings.delete,
                    icon = Icons.Filled.Delete,
                    onClick = { confirmDelete = true },
                    modifier = Modifier.weight(0.9f)
                )
                FormPrimaryButton(
                    text = strings.save,
                    icon = Icons.Filled.Check,
                    modifier = Modifier.weight(1.3f),
                    onClick = {
                        val total = CurrencyFormatter.parseTakaToPoisha(totalText)
                        val paid = if (txType == LedgerTransactionType.SHOP_PURCHASE) {
                            CurrencyFormatter.parseTakaToPoisha(paidText.ifBlank { "0" })
                        } else total
                        if (total == null || total <= 0L || paid == null || paid < 0L) {
                            errorMsg = strings.invalidAmountError
                            return@FormPrimaryButton
                        }
                        if (txType == LedgerTransactionType.SHOP_PURCHASE && paid > total) {
                            errorMsg = strings.paidExceedsTotalError
                            return@FormPrimaryButton
                        }
                        onUpdate(total, paid, noteText.trim(), selectedCategoryId, paymentMethod, selectedDateMillis, reasonText.trim())
                    }
                )
            }
        }
    ) {
        // Mockup-style centered amount hero (live from the total field below)
        val heroCategory = categories.firstOrNull { it.id == selectedCategoryId }
        val heroTitle = heroCategory?.let { if (isBn) it.nameBn else it.nameEn }
            ?: when (txType) {
                LedgerTransactionType.INCOME -> strings.incomeLabel
                LedgerTransactionType.EXPENSE -> strings.expenseLabel
                LedgerTransactionType.SHOP_PURCHASE -> if (isBn) "দোকানের কেনাকাটা" else "Shop purchase"
                LedgerTransactionType.SHOP_DUE_PAYMENT -> strings.shopDueLabel
                LedgerTransactionType.LENDING_GIVEN -> if (isBn) "ধার দেওয়া" else "Lending given"
                LedgerTransactionType.LENDING_REPAYMENT -> if (isBn) "ধার ফেরত" else "Lending repaid"
                LedgerTransactionType.BORROWING_TAKEN -> if (isBn) "ধার নেওয়া" else "Borrowing taken"
                LedgerTransactionType.BORROWING_REPAYMENT -> if (isBn) "ধার পরিশোধ" else "Borrowing repaid"
            }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = heroTitle,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${if (isIncomeLike) "+" else "−"}${CurrencyFormatter.formatPoisha(parsedTotal, numerals)}",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontFamily = PlusJakartaSansFont,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                ),
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                text = if (txType == LedgerTransactionType.SHOP_PURCHASE) {
                    "${strings.totalPrice}: ${CurrencyFormatter.formatPoisha(parsedTotal, numerals)} • ${strings.paidAmount}: ${CurrencyFormatter.formatPoisha(parsedPaid, numerals)}"
                } else {
                    DateUtils.formatDate(selectedDateMillis, language, numerals)
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        HeroAmountInputCard(
            label = if (txType == LedgerTransactionType.SHOP_PURCHASE) strings.totalPrice else strings.amount,
            value = totalText,
            onValueChange = { totalText = it; errorMsg = null },
            accentColor = accent,
            accentContainerColor = accentBg,
            isError = errorMsg != null
        )

        if (txType == LedgerTransactionType.SHOP_PURCHASE) {
            FormFieldGroupCard {
                StyledFormTextField(
                    value = paidText,
                    onValueChange = { paidText = it; errorMsg = null },
                    label = strings.paidAmount,
                    prefixText = "৳ ",
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (computedDue > 0L) finance.payableContainer
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.remainingDue,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (computedDue > 0L) FontWeight.Bold else FontWeight.Medium,
                                color = if (computedDue > 0L) finance.payable
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (computedDue > 0L) {
                                Text(
                                    text = if (isBn) "আংশিক পরিশোধিত" else "Partially paid",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1
                                )
                            }
                        }
                        Text(
                            text = CurrencyFormatter.formatPoisha(computedDue, numerals),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = PlusJakartaSansFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (computedDue > 0L) finance.payable else finance.income,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (computedDue > 0L) {
                            Spacer(Modifier.width(10.dp))
                            Surface(
                                onClick = {
                                    paidText = CurrencyFormatter.poishaToPlainInput(parsedTotal)
                                    errorMsg = null
                                },
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Text(
                                    text = if (isBn) "পরিশোধ করুন" else "Pay now",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = finance.payable,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        if (lineItems.isNotEmpty()) {
            FormFieldGroupCard {
                FormSectionLabel(title = strings.itemEntry, icon = Icons.Filled.ReceiptLong)
                lineItems.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${item.productName} (${CurrencyFormatter.formatQuantityMillis(item.quantityMillis, numerals)} ${item.unit})",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = CurrencyFormatter.formatPoisha(item.lineTotalPoisha, numerals),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = PlusJakartaSansFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    if (idx < lineItems.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormSectionLabel(title = strings.date)
            FormDateSelectorRow(
                selectedDateMillis = selectedDateMillis,
                onSelectDate = { picked -> if (picked != null) selectedDateMillis = picked },
                onOpenDatePicker = { showDatePicker = true }
            )
        }

        if (matchingCategories.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormSectionLabel(title = strings.category, icon = Icons.Filled.Category)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    matchingCategories.forEach { cat ->
                        val selected = selectedCategoryId == cat.id
                        val label = if (isBn) cat.nameBn else cat.nameEn
                        FilterChip(
                            selected = selected,
                            onClick = { selectedCategoryId = cat.id },
                            label = { Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
                            leadingIcon = {
                                Icon(iconForKey(cat.iconKey), contentDescription = null, modifier = Modifier.size(16.dp))
                            },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormSectionLabel(title = strings.paymentMethod)
            PaymentMethodSelector(selected = paymentMethod, onSelect = { paymentMethod = it })
        }

        StyledFormTextField(
            value = noteText,
            onValueChange = { noteText = it },
            label = strings.description,
            leadingIcon = Icons.Filled.Description,
            singleLine = false,
            maxLines = 3,
            imeAction = ImeAction.Next
        )

        StyledFormTextField(
            value = reasonText,
            onValueChange = { reasonText = it },
            label = strings.correctionReason,
            placeholder = if (isBn) "সংশোধনের কারণ (ঐচ্ছিক)" else "Reason for edit (optional)",
            leadingIcon = Icons.Filled.HistoryEdu,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
        )

        FormErrorBanner(message = errorMsg)
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = DateUtils.toUtcPickerMillis(selectedDateMillis))
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { selectedDateMillis = DateUtils.fromUtcPickerMillis(it) }
                    showDatePicker = false
                }) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(strings.cancel) }
            }
        ) { DatePicker(state = pickerState) }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            shape = RoundedCornerShape(24.dp),
            icon = {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.errorContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(26.dp)
                    )
                }
            },
            title = { Text(strings.deleteTransaction, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = if (isBn) {
                        "আপনি কি নিশ্চিতভাবে এই লেনদেনটি মুছে ফেলতে চান? এটি আপনার ব্যালেন্স আপডেট করবে।"
                    } else {
                        "Are you sure you want to delete this transaction? Your balance will be updated."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    onClick = {
                        confirmDelete = false
                        onDelete(reasonText.ifBlank { "Deleted by user" })
                    }
                ) { Text(strings.delete, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text(strings.cancel) }
            }
        )
    }
}
