package com.rishav.shopvisit.ui.logvisit

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Notes
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.rishav.shopvisit.R
import com.rishav.shopvisit.di.AppViewModelFactory
import com.rishav.shopvisit.domain.model.VisitOutcome
import com.rishav.shopvisit.ui.logvisit.components.ErrorBanner
import com.rishav.shopvisit.ui.logvisit.components.OutcomeSelector
import com.rishav.shopvisit.ui.logvisit.components.SaveVisitBar
import com.rishav.shopvisit.ui.theme.ShopVisitTheme

/** Stateful entry point: wires [LogVisitViewModel] to the stateless [LogVisitScreen]. */
@Composable
fun LogVisitRoute(
    onBack: () -> Unit,
    onVisitSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: LogVisitViewModel = viewModel(factory = AppViewModelFactory)
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val currentOnVisitSaved by rememberUpdatedState(onVisitSaved)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                LogVisitEffect.VisitSaved -> currentOnVisitSaved()
            }
        }
    }

    LogVisitScreen(
        state = state,
        onIntent = viewModel::onIntent,
        onBack = onBack,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogVisitScreen(
    state: LogVisitUiState,
    onIntent: (LogVisitIntent) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.log_visit_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.navigate_back)
                        )
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        bottomBar = {
            SaveVisitBar(
                enabled = state.canSave,
                isSaving = state.isSaving,
                onSave = { onIntent(LogVisitIntent.Save) }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            ShopNameField(
                value = state.shopName,
                error = state.error?.takeIf { it == LogVisitError.MissingShopName },
                enabled = !state.isSaving,
                onValueChange = { onIntent(LogVisitIntent.ShopNameChanged(it)) }
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    stringResource(R.string.outcome_section_title),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }
                )
                OutcomeSelector(
                    selected = state.outcome,
                    enabled = !state.isSaving,
                    onSelected = { onIntent(LogVisitIntent.OutcomeChanged(it)) }
                )
            }

            NoteField(
                value = state.note,
                enabled = !state.isSaving,
                onValueChange = { onIntent(LogVisitIntent.NoteChanged(it)) }
            )

            AnimatedVisibility(
                visible = state.error == LogVisitError.SaveFailed,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                ErrorBanner(stringResource(LogVisitError.SaveFailed.messageRes))
            }
        }
    }
}

@Composable
private fun ShopNameField(
    value: String,
    error: LogVisitError?,
    enabled: Boolean,
    onValueChange: (String) -> Unit
) {
    val focusManager = LocalFocusManager.current
    val focusRequester = remember { FocusRequester() }

    // Jump straight into typing on a fresh form; don't steal focus when restoring a draft.
    LaunchedEffect(Unit) {
        if (value.isEmpty()) focusRequester.requestFocus()
    }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(R.string.shop_name_label)) },
        leadingIcon = { Icon(Icons.Outlined.Storefront, contentDescription = null) },
        supportingText = {
            Text(stringResource(error?.messageRes ?: R.string.field_required))
        },
        isError = error != null,
        enabled = enabled,
        singleLine = true,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = ImeAction.Next
        ),
        keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) }),
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
    )
}

@Composable
private fun NoteField(
    value: String,
    enabled: Boolean,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(R.string.note_label)) },
        placeholder = { Text(stringResource(R.string.note_placeholder)) },
        leadingIcon = { Icon(Icons.AutoMirrored.Outlined.Notes, contentDescription = null) },
        supportingText = {
            Text(
                stringResource(
                    R.string.note_counter,
                    value.length,
                    LogVisitUiState.NOTE_MAX_LENGTH
                )
            )
        },
        enabled = enabled,
        minLines = 3,
        maxLines = 6,
        shape = MaterialTheme.shapes.medium,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        modifier = Modifier.fillMaxWidth()
    )
}

@Preview(name = "Log visit · light", showBackground = true)
@Composable
private fun LogVisitScreenPreview() {
    ShopVisitTheme {
        LogVisitScreen(
            state = LogVisitUiState(
                shopName = "Corner Market",
                outcome = VisitOutcome.ORDER_PLACED,
                note = "Weekly order placed."
            ),
            onIntent = {},
            onBack = {}
        )
    }
}

@Preview(name = "Log visit · dark, error", uiMode = Configuration.UI_MODE_NIGHT_YES, showBackground = true)
@Composable
private fun LogVisitScreenErrorPreview() {
    ShopVisitTheme(darkTheme = true) {
        LogVisitScreen(
            state = LogVisitUiState(
                shopName = "Green Grocer",
                outcome = VisitOutcome.SHOP_CLOSED,
                error = LogVisitError.SaveFailed
            ),
            onIntent = {},
            onBack = {}
        )
    }
}

@Preview(name = "Log visit · saving, large text", fontScale = 1.5f, showBackground = true)
@Composable
private fun LogVisitScreenSavingPreview() {
    ShopVisitTheme {
        LogVisitScreen(
            state = LogVisitUiState(shopName = "Corner Market", isSaving = true),
            onIntent = {},
            onBack = {}
        )
    }
}
