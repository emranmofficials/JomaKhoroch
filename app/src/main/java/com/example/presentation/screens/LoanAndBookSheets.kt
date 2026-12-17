package com.example.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.core.localization.AppLanguage
import com.example.core.localization.LocalAppStrings
import com.example.core.localization.LocalLanguage
import com.example.core.localization.LocalNumeralStyle
import com.example.core.localization.localizedBookName
import com.example.core.util.CurrencyFormatter
import com.example.core.util.DateUtils
import com.example.data.local.entity.LedgerTransactionEntity
import com.example.data.local.entity.NotebookEntity
import com.example.domain.accounting.LoanDirection
import com.example.presentation.components.FormDateSelectorRow
import com.example.presentation.components.FormErrorBanner
import com.example.presentation.components.FormFieldGroupCard
import com.example.presentation.components.FormModalSheet
import com.example.presentation.components.FormPrimaryButton
import com.example.presentation.components.FormSectionLabel
import com.example.presentation.components.HeroAmountInputCard
import com.example.presentation.components.PaymentMethodSelector
import com.example.presentation.components.StyledFormTextField
import com.example.presentation.state.LoanWithBalance
import com.example.ui.theme.LocalFinanceColors
import com.example.ui.theme.PlusJakartaSansFont

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPersonalLoanSheet(
    direction: LoanDirection,
    onSave: (
        personName: String,
        phone: String,
        principalPoisha: Long,
        loanDate: Long,
        dueDate: Long?,
        description: String,
        paymentMethod: String
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalLanguage.current
    val finance = LocalFinanceColors.current
    val focusManager = LocalFocusManager.current
    val isBn = language == AppLanguage.BANGLA
    val isGiven = direction == LoanDirection.GIVEN

    val accent = if (isGiven) finance.receivable else finance.payable
    val accentBg = if (isGiven) finance.receivableContainer else finance.payableContainer
    val accentBorder = if (isGiven) finance.receivableBorder else finance.payableBorder

    var personName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("CASH") }
    var dueDateMillis by remember { mutableStateOf<Long?>(null) }
    var showDueDatePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf(false) }
    var amountError by remember { mutableStateOf(false) }

    FormModalSheet(
        title = if (isGiven) strings.moneyGiven else strings.moneyBorrowed,
        subtitle = if (isGiven) {
            if (isBn) "কাউকে ধার দিলে বা পাওনা থাকলে লিখুন" else "Record money you lent to someone"
        } else {
            if (isBn) "কারো কাছ থেকে ধার নিলে লিখুন" else "Record money you borrowed"
        },
        headerIcon = if (isGiven) Icons.Filled.ArrowUpward else Icons.Filled.Handshake,
        accentColor = accent,
        accentContainerColor = accentBg,
        onDismiss = onDismiss,
        footer = {
            FormPrimaryButton(
                text = strings.save,
                icon = Icons.Filled.Check,
                modifier = Modifier.testTag("save_loan_button"),
                onClick = {
                    if (personName.isBlank()) {
                        nameError = true
                        errorMsg = strings.requiredFieldError
                        return@FormPrimaryButton
                    }
                    val poisha = CurrencyFormatter.parseTakaToPoisha(amountText)
                    if (poisha == null || poisha <= 0L) {
                        amountError = true
                        errorMsg = strings.invalidAmountError
                        return@FormPrimaryButton
                    }
                    onSave(
                        personName.trim(),
                        phone.trim(),
                        poisha,
                        System.currentTimeMillis(),
                        dueDateMillis,
                        description.trim(),
                        paymentMethod
                    )
                }
            )
        }
    ) {
        HeroAmountInputCard(
            label = strings.amount,
            value = amountText,
            onValueChange = {
                amountText = it
                amountError = false
                errorMsg = null
            },
            accentColor = accent,
            accentContainerColor = accentBg,
            accentBorderColor = accentBorder,
            isError = amountError,
            inputTestTag = "loan_amount_input",
            presets = remember { listOf(500L, 1000L, 2000L, 5000L, 10000L) }
        )

        FormFieldGroupCard {
            StyledFormTextField(
                value = personName,
                onValueChange = {
                    personName = it
                    nameError = false
                    errorMsg = null
                },
                label = if (isGiven) strings.personName else strings.lenderName,
                leadingIcon = Icons.Filled.Person,
                isError = nameError,
                imeAction = ImeAction.Next,
                modifier = Modifier.testTag("loan_person_input")
            )
            StyledFormTextField(
                value = phone,
                onValueChange = { phone = it },
                label = if (isBn) "${strings.phoneNumber} (ঐচ্ছিক)" else "${strings.phoneNumber} (Optional)",
                leadingIcon = Icons.Filled.Phone,
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormSectionLabel(title = strings.paymentMethod)
            PaymentMethodSelector(selected = paymentMethod, onSelect = { paymentMethod = it })
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormSectionLabel(
                title = if (isBn) "${strings.dueDate} (ঐচ্ছিক)" else "${strings.dueDate} (Optional)"
            )
            FormDateSelectorRow(
                selectedDateMillis = dueDateMillis,
                onSelectDate = { dueDateMillis = it },
                onOpenDatePicker = { showDueDatePicker = true },
                futureMode = true,
                allowClear = true,
                emptyPlaceholder = if (isBn) "তারিখ বাছুন" else "Pick Date"
            )
        }

        StyledFormTextField(
            value = description,
            onValueChange = { description = it },
            label = strings.description,
            placeholder = if (isBn) "কারণ বা মন্তব্য লিখুন (ঐচ্ছিক)" else "Notes or purpose (optional)",
            leadingIcon = Icons.Filled.Description,
            singleLine = false,
            maxLines = 2,
            imeAction = ImeAction.Done,
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
        )

        FormErrorBanner(message = errorMsg)
    }

    if (showDueDatePicker) {
        val state = rememberDatePickerState(initialSelectedDateMillis = DateUtils.toUtcPickerMillis(dueDateMillis ?: System.currentTimeMillis()))
        DatePickerDialog(
            onDismissRequest = { showDueDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    dueDateMillis = state.selectedDateMillis?.let { DateUtils.fromUtcPickerMillis(it) }
                    showDueDatePicker = false
                }) { Text(strings.confirm) }
            },
            dismissButton = {
                TextButton(onClick = { showDueDatePicker = false }) { Text(strings.cancel) }
            }
        ) { DatePicker(state = state) }
    }
}

@Composable
fun LoanRepaymentSheet(
    loanWithBalance: LoanWithBalance,
    allTransactions: List<LedgerTransactionEntity>,
    onRepay: (paymentPoisha: Long, paymentMethod: String, note: String, dateMillis: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalLanguage.current
    val numerals = LocalNumeralStyle.current
    val finance = LocalFinanceColors.current
    val focusManager = LocalFocusManager.current
    val isBn = language == AppLanguage.BANGLA

    val isGiven = loanWithBalance.balance.direction == LoanDirection.GIVEN
    val remaining = loanWithBalance.balance.remainingPoisha
    val principal = loanWithBalance.balance.principalPoisha
    val repaid = loanWithBalance.balance.totalRepaidPoisha.coerceAtLeast(0L)
    val progressFraction = if (principal > 0L) (repaid.toFloat() / principal.toFloat()).coerceIn(0f, 1f) else 1f

    val accent = if (isGiven) finance.receivable else finance.payable
    val accentBg = if (isGiven) finance.receivableContainer else finance.payableContainer
    val accentBorder = if (isGiven) finance.receivableBorder else finance.payableBorder

    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("CASH") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val history = remember(allTransactions, loanWithBalance.loan.id) {
        allTransactions.filter { it.loanId == loanWithBalance.loan.id }
    }

    FormModalSheet(
        title = loanWithBalance.loan.personName,
        subtitle = if (isGiven) strings.receiveRepayment else strings.makeRepayment,
        headerIcon = if (isGiven) Icons.Filled.ArrowDownward else Icons.Filled.ArrowUpward,
        accentColor = accent,
        accentContainerColor = accentBg,
        onDismiss = onDismiss,
        footer = if (remaining > 0L) {
            {
                FormPrimaryButton(
                    text = if (isGiven) strings.receiveRepayment else strings.makeRepayment,
                    icon = Icons.Filled.Check,
                    onClick = {
                        val pay = CurrencyFormatter.parseTakaToPoisha(amountText)
                        if (pay == null || pay <= 0L) {
                            errorMsg = strings.invalidAmountError
                            return@FormPrimaryButton
                        }
                        if (pay > remaining) {
                            errorMsg = strings.paymentExceedsDueError
                            return@FormPrimaryButton
                        }
                        onRepay(pay, paymentMethod, noteText.trim(), System.currentTimeMillis())
                    }
                )
            }
        } else null
    ) {
        // Balance Summary & Progress Card
        Surface(
            color = accentBg,
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, accentBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isGiven) strings.remainingReceivable else strings.remainingPayable,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = CurrencyFormatter.formatPoisha(remaining, numerals),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = PlusJakartaSansFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = accent
                        )
                    }
                    if (remaining > 0L) {
                        Surface(
                            onClick = {
                                amountText = CurrencyFormatter.poishaToPlainInput(remaining)
                                errorMsg = null
                            },
                            shape = RoundedCornerShape(50),
                            color = accent
                        ) {
                            Text(
                                text = if (isBn) "সম্পূর্ণ পরিশোধ" else "Pay Full",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = finance.incomeContainer
                        ) {
                            Text(
                                text = strings.settled,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = finance.income,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(50)),
                    color = accent,
                    trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${if (isBn) "মোট" else "Total"}: ${CurrencyFormatter.formatPoisha(principal, numerals)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${if (isBn) "পরিশোধিত" else "Paid"}: ${CurrencyFormatter.formatPoisha(repaid, numerals)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = finance.income
                    )
                }
            }
        }

        if (remaining > 0L) {
            HeroAmountInputCard(
                label = strings.amount,
                value = amountText,
                onValueChange = { amountText = it; errorMsg = null },
                accentColor = accent,
                accentContainerColor = accentBg,
                accentBorderColor = accentBorder,
                isError = errorMsg != null,
                trailingActionLabel = if (isBn) "সম্পূর্ণ" else "Full",
                onTrailingAction = {
                    amountText = CurrencyFormatter.poishaToPlainInput(remaining)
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
                placeholder = if (isBn) "পরিশোধের নোট (ঐচ্ছিক)" else "Repayment note (optional)",
                leadingIcon = Icons.Filled.Description,
                imeAction = ImeAction.Done,
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
            )

            FormErrorBanner(message = errorMsg)
        }

        if (history.isNotEmpty()) {
            FormFieldGroupCard {
                FormSectionLabel(title = strings.repaymentHistory, icon = Icons.Filled.History)
                history.forEachIndexed { idx, tx ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = DateUtils.formatDate(tx.transactionDate, language, numerals),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (tx.note.isNotBlank()) {
                                Text(
                                    text = tx.note,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Text(
                            text = CurrencyFormatter.formatPoisha(tx.paidAmountPoisha, numerals),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = PlusJakartaSansFont,
                                fontWeight = FontWeight.Bold
                            ),
                            color = finance.income
                        )
                    }
                    if (idx < history.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}

@Composable
fun AddAccountBookSheet(
    onSave: (name: String, type: String, iconKey: String, openingPoisha: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val finance = LocalFinanceColors.current
    val haptic = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val isBn = LocalLanguage.current == AppLanguage.BANGLA

    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("PERSONAL") }
    var openingText by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var nameError by remember { mutableStateOf(false) }

    val types = listOf(
        Triple("PERSONAL", strings.personalBook, Pair("person", Icons.Filled.Person)),
        Triple("FAMILY", strings.familyBook, Pair("family", Icons.Filled.FamilyRestroom)),
        Triple("BUSINESS", strings.businessBook, Pair("business", Icons.Filled.BusinessCenter)),
        Triple("CUSTOM", strings.customBook, Pair("book", Icons.Filled.Book))
    )

    FormModalSheet(
        title = strings.addBook,
        subtitle = if (isBn) "ব্যক্তিগত, পরিবার বা ব্যবসার আলাদা খাতা খুলুন" else "Create a separate ledger book",
        headerIcon = Icons.Filled.Book,
        onDismiss = onDismiss,
        footer = {
            FormPrimaryButton(
                text = strings.save,
                icon = Icons.Filled.Check,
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
                    val iconKey = types.first { it.first == selectedType }.third.first
                    onSave(name.trim(), selectedType, iconKey, opening)
                }
            )
        }
    ) {
        StyledFormTextField(
            value = name,
            onValueChange = {
                name = it
                nameError = false
                errorMsg = null
            },
            label = strings.bookName,
            placeholder = if (isBn) "যেমন: ব্যক্তিগত হিসাব, দোকানের খাতা" else "e.g., Personal Ledger, Shop Book",
            leadingIcon = Icons.Filled.Book,
            isError = nameError,
            imeAction = ImeAction.Next,
            modifier = Modifier.testTag("book_name_input")
        )

        // Responsive 2x2 Book Type Grid (never overflows horizontally!)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FormSectionLabel(title = if (isBn) "খাতার ধরন নির্বাচন করুন" else "Choose Book Type")
            types.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowItems.forEach { (typeKey, label, iconPair) ->
                        val selected = selectedType == typeKey
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedType = typeKey
                                }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceContainer
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = iconPair.second,
                                        contentDescription = null,
                                        tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        HeroAmountInputCard(
            label = "${strings.openingBalance} (৳)",
            value = openingText,
            onValueChange = { openingText = it; errorMsg = null },
            accentColor = finance.income,
            accentContainerColor = finance.incomeContainer,
            accentBorderColor = finance.incomeBorder,
            imeAction = ImeAction.Done,
            onImeAction = { focusManager.clearFocus() }
        )

        FormErrorBanner(message = errorMsg)
    }
}

@Composable
fun DeleteBookPolicyDialog(
    book: NotebookEntity,
    onArchive: () -> Unit,
    onPermanentDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val strings = LocalAppStrings.current
    val language = LocalLanguage.current
    val focusManager = LocalFocusManager.current
    val displayName = localizedBookName(book.name, book.type, language)
    var typedName by remember { mutableStateOf("") }
    val nameMatches = typedName.trim().equals(displayName.trim(), ignoreCase = true) ||
        typedName.trim().equals(book.name.trim(), ignoreCase = true)

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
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
        title = { Text(strings.deleteBookConfirmTitle, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = strings.deleteBookConfirmDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                StyledFormTextField(
                    value = typedName,
                    onValueChange = { typedName = it },
                    label = "${strings.typeBookNameToConfirm}: $displayName",
                    imeAction = ImeAction.Done,
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!book.isArchived) {
                    OutlinedButton(
                        onClick = onArchive,
                        shape = RoundedCornerShape(12.dp)
                    ) { Text(strings.archiveBook) }
                }
                Button(
                    enabled = nameMatches,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    onClick = onPermanentDelete
                ) { Text(strings.deleteBookPermanently, fontWeight = FontWeight.Bold) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}
