/*
 * Copyright (C) 2023 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.example.reply.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.MarkEmailUnread
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.reply.R
import com.example.reply.data.Email
import com.example.reply.data.MailboxType

@Composable
fun ReplyDetailsScreen(
    replyUiState: ReplyUiState,
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier,
    emailActions: ReplyEmailActions = ReplyEmailActions(),
    isFullScreen: Boolean = false
) {
    BackHandler {
        onBackPressed()
    }
    val email = replyUiState.currentSelectedEmail
    Box(modifier = modifier) {
        if (email.id == -1L) {
            // No hay ningún correo seleccionado (por ejemplo, la bandeja está vacía)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .testTag(stringResource(R.string.details_screen))
                    .fillMaxSize()
                    .background(color = MaterialTheme.colorScheme.inverseOnSurface)
            ) {
                Text(
                    text = stringResource(R.string.no_email_selected),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.outline,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(
                    top = WindowInsets.safeDrawing.asPaddingValues().calculateTopPadding(),
                ),
                modifier = Modifier
                    .testTag(stringResource(R.string.details_screen))
                    .fillMaxSize()
                    .background(color = MaterialTheme.colorScheme.inverseOnSurface)
            ) {
                item {
                    if (isFullScreen) {
                        ReplyDetailsScreenTopBar(
                            onBackPressed,
                            replyUiState,
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    bottom = dimensionResource(R.dimen.detail_topbar_padding_bottom),
                                    top = dimensionResource(R.dimen.topbar_padding_vertical)
                                )
                        )
                    }
                    ReplyEmailDetailsCard(
                        email = email,
                        mailboxType = replyUiState.currentMailbox,
                        emailActions = emailActions,
                        isFullScreen = isFullScreen,
                        modifier = if (isFullScreen) {
                            Modifier.padding(horizontal = dimensionResource(R.dimen.detail_card_outer_padding_horizontal))
                        } else {
                            Modifier
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ReplyDetailsScreenTopBar(
    onBackButtonClicked: () -> Unit,
    replyUiState: ReplyUiState,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBackButtonClicked,
            modifier = Modifier
                .padding(horizontal = dimensionResource(R.dimen.detail_topbar_back_button_padding_horizontal))
                .background(MaterialTheme.colorScheme.surface, shape = CircleShape),
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = stringResource(id = R.string.navigation_back)
            )
        }
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = dimensionResource(R.dimen.detail_subject_padding_end))
        ) {
            Text(
                text = replyUiState.currentSelectedEmail.subjectText(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ReplyEmailDetailsCard(
    email: Email,
    mailboxType: MailboxType,
    emailActions: ReplyEmailActions,
    modifier: Modifier = Modifier,
    isFullScreen: Boolean = false
) {
    val context = LocalContext.current
    val displayToast = { text: String ->
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
    }
    var showDeleteDialog by remember(email.id) { mutableStateOf(false) }
    val deletedMessage = stringResource(R.string.email_deleted)

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(R.dimen.detail_card_inner_padding))
        ) {
            DetailsScreenHeader(
                email = email,
                onStarClick = { emailActions.onStarToggle(email) },
                onReadToggle = { emailActions.onReadToggle(email) },
                onDeleteClick = { showDeleteDialog = true },
                modifier = Modifier.fillMaxWidth()
            )
            if (isFullScreen) {
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.detail_content_padding_top)))
            } else {
                Text(
                    text = email.subjectText(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(
                        top = dimensionResource(R.dimen.detail_content_padding_top),
                        bottom = dimensionResource(R.dimen.detail_expanded_subject_body_spacing)
                    ),
                )
            }
            Text(
                text = email.bodyText(),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            DetailsScreenButtonBar(
                email = email,
                mailboxType = mailboxType,
                emailActions = emailActions,
                onDeleteClick = { showDeleteDialog = true },
                displayToast = displayToast
            )
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            icon = { Icon(Icons.Default.Delete, contentDescription = null) },
            title = { Text(stringResource(R.string.delete_dialog_title)) },
            text = { Text(stringResource(R.string.delete_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        emailActions.onDelete(email)
                        displayToast(deletedMessage)
                    }
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun DetailsScreenButtonBar(
    email: Email,
    mailboxType: MailboxType,
    emailActions: ReplyEmailActions,
    onDeleteClick: () -> Unit,
    displayToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val movedMessage = stringResource(R.string.moved_to_inbox)
    Box(modifier = modifier) {
        when (mailboxType) {
            MailboxType.Drafts ->
                ActionButton(
                    text = stringResource(id = R.string.continue_composing),
                    onButtonClicked = {
                        emailActions.onOpenComposer(
                            ComposerState(
                                draftId = email.id,
                                to = email.customRecipient ?: "",
                                subject = email.customSubject
                                    ?: if (email.subject != -1) context.getString(email.subject) else "",
                                body = email.bodyText(context),
                            )
                        )
                    }
                )

            MailboxType.Spam ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            vertical = dimensionResource(R.dimen.detail_button_bar_padding_vertical)
                        ),
                    horizontalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.detail_button_bar_item_spacing)
                    ),
                ) {
                    ActionButton(
                        text = stringResource(id = R.string.move_to_inbox),
                        onButtonClicked = {
                            emailActions.onMoveToInbox(email)
                            displayToast(movedMessage)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ActionButton(
                        text = stringResource(id = R.string.delete),
                        onButtonClicked = { onDeleteClick() },
                        containIrreversibleAction = true,
                        modifier = Modifier.weight(1f)
                    )
                }

            MailboxType.Sent, MailboxType.Inbox ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            vertical = dimensionResource(R.dimen.detail_button_bar_padding_vertical)
                        ),
                    horizontalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.detail_button_bar_item_spacing)
                    ),
                ) {
                    ActionButton(
                        text = stringResource(id = R.string.reply),
                        onButtonClicked = {
                            emailActions.onOpenComposer(replyComposer(email, replyAll = false, context))
                        },
                        modifier = Modifier.weight(1f)
                    )
                    ActionButton(
                        text = stringResource(id = R.string.reply_all),
                        onButtonClicked = {
                            emailActions.onOpenComposer(replyComposer(email, replyAll = true, context))
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
        }
    }
}

/** Prepara la ventana de redactar para responder a [email]. */
private fun replyComposer(
    email: Email,
    replyAll: Boolean,
    context: android.content.Context
): ComposerState {
    // Si el correo lo escribimos nosotros, respondemos al mismo destinatario
    val mainRecipient = email.customRecipient ?: context.getString(email.sender.email)
    val recipients = if (replyAll) {
        listOf(mainRecipient) + email.recipients
            .filter { it.id != -1L && it.id != email.sender.id }
            .map { context.getString(it.email) }
    } else {
        listOf(mainRecipient)
    }
    val subject = email.subjectText(context)
    val prefix = context.getString(R.string.reply_prefix)
    return ComposerState(
        to = recipients.joinToString(", "),
        subject = if (subject.startsWith(prefix)) subject else prefix + subject,
    )
}

@Composable
private fun DetailsScreenHeader(
    email: Email,
    onStarClick: () -> Unit,
    onReadToggle: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        ReplyProfileImage(
            drawableResource = email.sender.avatar,
            description = stringResource(email.sender.firstName) + " "
                    + stringResource(email.sender.lastName),
            modifier = Modifier.size(
                dimensionResource(R.dimen.email_header_profile_size)
            )
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(
                    horizontal = dimensionResource(R.dimen.email_header_content_padding_horizontal),
                    vertical = dimensionResource(R.dimen.email_header_content_padding_vertical)
                ),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = email.headerName(),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(email.createdAt),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.outline
            )
        }
        IconButton(onClick = onReadToggle) {
            Icon(
                imageVector = if (email.isRead) Icons.Default.MarkEmailUnread else Icons.Default.MarkEmailRead,
                contentDescription = stringResource(
                    if (email.isRead) R.string.mark_as_unread else R.string.mark_as_read
                ),
                tint = MaterialTheme.colorScheme.outline
            )
        }
        IconButton(onClick = onDeleteClick) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = stringResource(R.string.delete),
                tint = MaterialTheme.colorScheme.outline
            )
        }
        ReplyStarButton(isStarred = email.isStarred, onClick = onStarClick)
    }
}

@Composable
private fun ActionButton(
    text: String,
    onButtonClicked: () -> Unit,
    modifier: Modifier = Modifier,
    containIrreversibleAction: Boolean = false,
) {
    Box(modifier = modifier) {
        Button(
            onClick = onButtonClicked,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = dimensionResource(R.dimen.detail_action_button_padding_vertical)),
            colors = ButtonDefaults.buttonColors(
                containerColor =
                if (containIrreversibleAction) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                }
            )
        ) {
            Text(
                text = text,
                color = if (containIrreversibleAction) {
                    MaterialTheme.colorScheme.onError
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                }
            )
        }
    }
}
