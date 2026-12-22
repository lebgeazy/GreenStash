/**
 * MIT License
 *
 * Copyright (c) [2022 - Present] Stɑrry Shivɑm
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.starry.greenstash.ui.screens.home.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.starry.greenstash.R
import com.starry.greenstash.database.expense.Expense
import com.starry.greenstash.ui.screens.home.MoneyTrackingViewModel
import com.starry.greenstash.ui.theme.greenstashFont
import com.starry.greenstash.utils.NumberUtils
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

private val Gold = Color(0xFFC28A00)
private val GoldDark = Color(0xFF705000)
private val GoldBackground = Color(0xFFFFF8E7)
private val GoldContainer = Color(0xFFFFEDBE)
private val ExpenseCategories = listOf(
    "Food & drink",
    "Transport",
    "Bills",
    "Shopping",
    "Health",
    "Education",
    "Entertainment",
    "Other"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoneyTrackingScreen(onShowSavings: () -> Unit) {
    val viewModel: MoneyTrackingViewModel = hiltViewModel()
    val expenses by viewModel.expenses.observeAsState(emptyList())
    var editingExpense by remember { mutableStateOf<Expense?>(null) }
    var showExpenseDialog by remember { mutableStateOf(false) }
    var deletingExpense by remember { mutableStateOf<Expense?>(null) }
    val currencyCode = viewModel.getCurrencyCode()
    val today = LocalDate.now()
    val monthExpenses = expenses.filter {
        Instant.ofEpochMilli(it.date).atZone(ZoneId.systemDefault()).toLocalDate()
            .let { date -> date.year == today.year && date.month == today.month }
    }
    val monthTotal = monthExpenses.sumOf { it.amount }
    val categoryTotals = monthExpenses.groupBy { it.category }
        .mapValues { (_, entries) -> entries.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }

    Scaffold(
        containerColor = GoldBackground,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(R.string.money_tracking_title),
                            color = GoldDark,
                            fontFamily = greenstashFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = stringResource(R.string.money_tracking_swipe_hint),
                            color = GoldDark.copy(alpha = 0.75f),
                            fontFamily = greenstashFont,
                            fontSize = 12.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onShowSavings) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.savings_goals_button),
                            tint = GoldDark
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onShowSavings) {
                        Icon(
                            imageVector = Icons.Filled.Savings,
                            contentDescription = stringResource(R.string.savings_goals_button),
                            tint = GoldDark
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = GoldBackground)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingExpense = null
                    showExpenseDialog = true
                },
                containerColor = Gold,
                contentColor = Color.White,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.add_expense), fontFamily = greenstashFont) }
            )
        }
    ) { contentPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(contentPadding)
                .background(GoldBackground),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp,
                top = 12.dp,
                end = 16.dp,
                bottom = 96.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = GoldContainer)
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            stringResource(R.string.money_tracking_month_total),
                            color = GoldDark,
                            fontFamily = greenstashFont
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            NumberUtils.formatCurrency(monthTotal, currencyCode),
                            color = GoldDark,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = greenstashFont
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(
                                R.string.money_tracking_entry_count,
                                monthExpenses.size
                            ),
                            color = GoldDark.copy(alpha = 0.8f),
                            fontFamily = greenstashFont
                        )
                    }
                }
            }

            if (categoryTotals.isNotEmpty()) {
                item {
                    Text(
                        text = stringResource(R.string.money_tracking_categories),
                        color = GoldDark,
                        fontFamily = greenstashFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                items(categoryTotals, key = { it.first }) { (category, total) ->
                    CategoryTotalRow(
                        category = category,
                        total = total,
                        fraction = if (monthTotal > 0) (total / monthTotal).toFloat() else 0f,
                        currencyCode = currencyCode
                    )
                }
            }

            item {
                Text(
                    text = stringResource(R.string.money_tracking_journal),
                    color = GoldDark,
                    fontFamily = greenstashFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (expenses.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ReceiptLong,
                                contentDescription = null,
                                tint = Gold,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = stringResource(R.string.money_tracking_empty_title),
                                color = GoldDark,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = greenstashFont
                            )
                            Text(
                                text = stringResource(R.string.money_tracking_empty_message),
                                color = GoldDark.copy(alpha = 0.8f),
                                fontFamily = greenstashFont
                            )
                        }
                    }
                }
            } else {
                items(expenses, key = { it.expenseId }) { expense ->
                    ExpenseRow(
                        expense = expense,
                        currencyCode = currencyCode,
                        onEdit = {
                            editingExpense = expense
                            showExpenseDialog = true
                        },
                        onDelete = { deletingExpense = expense }
                    )
                }
            }
        }
    }

    if (showExpenseDialog) {
        ExpenseEditorDialog(
            expense = editingExpense,
            currencyCode = currencyCode,
            onDismiss = { showExpenseDialog = false },
            onSave = {
                viewModel.saveExpense(it)
                showExpenseDialog = false
            }
        )
    }

    deletingExpense?.let { expense ->
        AlertDialog(
            onDismissRequest = { deletingExpense = null },
            title = { Text(stringResource(R.string.money_tracking_delete_title)) },
            text = { Text(stringResource(R.string.money_tracking_delete_message, expense.title)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteExpense(expense)
                        deletingExpense = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = GoldDark)
                ) { Text(stringResource(R.string.money_tracking_delete_action)) }
            },
            dismissButton = {
                TextButton(
                    onClick = { deletingExpense = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = GoldDark)
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun CategoryTotalRow(
    category: String,
    total: Double,
    fraction: Float,
    currencyCode: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.8f))
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(category, color = GoldDark, fontFamily = greenstashFont)
                Text(
                    NumberUtils.formatCurrency(total, currencyCode),
                    color = GoldDark,
                    fontFamily = greenstashFont,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(8.dp))
            androidx.compose.material3.LinearProgressIndicator(
                progress = { fraction.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = Gold,
                trackColor = Gold.copy(alpha = 0.18f)
            )
        }
    }
}

@Composable
private fun ExpenseRow(
    expense: Expense,
    currencyCode: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val locale = LocalConfiguration.current.locales[0]
    val dateText = remember(expense.date, locale) {
        Instant.ofEpochMilli(expense.date)
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
            .format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy", locale))
    }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.88f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, top = 10.dp, end = 4.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.ReceiptLong, contentDescription = null, tint = Gold)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    expense.title,
                    color = GoldDark,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = greenstashFont
                )
                Text(
                    "${expense.category} · $dateText",
                    color = GoldDark.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    fontFamily = greenstashFont
                )
                if (expense.notes.isNotBlank()) {
                    Text(
                        expense.notes,
                        color = GoldDark.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                        fontFamily = greenstashFont
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    NumberUtils.formatCurrency(expense.amount, currencyCode),
                    color = GoldDark,
                    fontWeight = FontWeight.Bold,
                    fontFamily = greenstashFont
                )
                Row {
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Filled.Edit,
                            contentDescription = stringResource(R.string.money_tracking_edit_entry),
                            tint = GoldDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.size(36.dp)) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.money_tracking_delete_entry),
                            tint = GoldDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExpenseEditorDialog(
    expense: Expense?,
    currencyCode: String,
    onDismiss: () -> Unit,
    onSave: (Expense) -> Unit
) {
    var title by remember(expense) { mutableStateOf(expense?.title.orEmpty()) }
    var amount by remember(expense) {
        mutableStateOf(expense?.amount?.toString().orEmpty())
    }
    var category by remember(expense) {
        mutableStateOf(expense?.category ?: ExpenseCategories.first())
    }
    var notes by remember(expense) { mutableStateOf(expense?.notes.orEmpty()) }
    var categoryMenuExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var validationMessage by remember { mutableStateOf<String?>(null) }
    val initialDateMillis = remember(expense) {
        expense?.date?.let {
            Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
                .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        } ?: LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialDateMillis)
    val locale = LocalConfiguration.current.locales[0]
    val selectedDate = datePickerState.selectedDateMillis?.let {
        Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate()
    } ?: LocalDate.now()
    val dateText = selectedDate.format(
        DateTimeFormatter.ofPattern("EEE, d MMM yyyy", locale)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (expense == null) R.string.money_tracking_add_title
                    else R.string.money_tracking_edit_title
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; validationMessage = null },
                    label = { Text(stringResource(R.string.money_tracking_expense_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it; validationMessage = null },
                    label = { Text(stringResource(R.string.money_tracking_amount, currencyCode)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box {
                    Button(
                        onClick = { categoryMenuExpanded = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Gold,
                            contentColor = Color.White
                        )
                    ) {
                        Text(category)
                    }
                    DropdownMenu(
                        expanded = categoryMenuExpanded,
                        onDismissRequest = { categoryMenuExpanded = false }
                    ) {
                        ExpenseCategories.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    category = option
                                    categoryMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                TextButton(
                    onClick = { showDatePicker = true },
                    colors = ButtonDefaults.textButtonColors(contentColor = GoldDark)
                ) {
                    Text(stringResource(R.string.money_tracking_date, dateText))
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(stringResource(R.string.money_tracking_notes)) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 3
                )
                validationMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            }
        },
        confirmButton = {
            val validationText = stringResource(R.string.money_tracking_validation)
            TextButton(
                onClick = {
                    val parsedAmount = amount.toDoubleOrNull()
                    if (
                        title.isBlank() || parsedAmount == null ||
                        !parsedAmount.isFinite() || parsedAmount <= 0.0
                    ) {
                        validationMessage = validationText
                    } else {
                        val dateMillis = selectedDate.atStartOfDay(ZoneId.systemDefault())
                            .toInstant().toEpochMilli()
                        onSave(
                            Expense(
                                title = title.trim(),
                                amount = parsedAmount,
                                category = category,
                                date = dateMillis,
                                notes = notes.trim(),
                                expenseId = expense?.expenseId ?: 0L
                            )
                        )
                    }
                },
                colors = ButtonDefaults.textButtonColors(contentColor = GoldDark)
            ) { Text(stringResource(R.string.money_tracking_save)) }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = GoldDark)
            ) { Text(stringResource(R.string.cancel)) }
        }
    )

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = GoldDark)
                ) {
                    Text(stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = GoldDark)
                ) {
                    Text(stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}
