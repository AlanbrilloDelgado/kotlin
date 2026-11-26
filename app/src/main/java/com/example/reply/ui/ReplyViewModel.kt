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

import androidx.lifecycle.ViewModel
import com.example.reply.R
import com.example.reply.data.Email
import com.example.reply.data.MailboxType
import com.example.reply.data.local.LocalAccountsDataProvider
import com.example.reply.data.local.LocalEmailsDataProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class ReplyViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ReplyUiState())
    val uiState: StateFlow<ReplyUiState> = _uiState

    /** Copia editable de todos los correos (se pueden borrar, mover, marcar, etc.) */
    private var allEmails: List<Email> = LocalEmailsDataProvider.allEmails

    init {
        initializeUIState()
    }

    private fun initializeUIState() {
        val mailboxes: Map<MailboxType, List<Email>> = allEmails.groupBy { it.mailbox }
        _uiState.value =
            ReplyUiState(
                mailboxes = mailboxes,
                currentSelectedEmail = mailboxes[MailboxType.Inbox]?.firstOrNull()
                    ?: LocalEmailsDataProvider.defaultEmail
            )
    }

    /**
     * Aplica [transform] a la lista de correos y vuelve a agrupar las bandejas.
     * El correo seleccionado se actualiza con su versión nueva (o se cambia si ya no existe
     * en la bandeja actual).
     */
    private fun updateEmails(transform: (List<Email>) -> List<Email>) {
        allEmails = transform(allEmails)
        _uiState.update { state ->
            val mailboxes = allEmails.groupBy { it.mailbox }
            val selected = allEmails.firstOrNull {
                it.id == state.currentSelectedEmail.id && it.mailbox == state.currentMailbox
            } ?: mailboxes[state.currentMailbox]?.firstOrNull()
            ?: LocalEmailsDataProvider.defaultEmail
            state.copy(mailboxes = mailboxes, currentSelectedEmail = selected)
        }
    }

    private fun updateEmail(id: Long, transform: (Email) -> Email) {
        updateEmails { emails -> emails.map { if (it.id == id) transform(it) else it } }
    }

    fun updateDetailsScreenStates(email: Email) {
        // Abrir un correo lo marca como leído
        updateEmail(email.id) { it.copy(isRead = true) }
        _uiState.update {
            it.copy(
                currentSelectedEmail = allEmails.firstOrNull { e -> e.id == email.id } ?: email,
                isShowingHomepage = false
            )
        }
    }

    fun resetHomeScreenStates() {
        _uiState.update {
            it.copy(
                currentSelectedEmail = it.mailboxes[it.currentMailbox]?.firstOrNull()
                    ?: LocalEmailsDataProvider.defaultEmail,
                isShowingHomepage = true
            )
        }
    }

    fun updateCurrentMailbox(mailboxType: MailboxType) {
        _uiState.update {
            it.copy(
                currentMailbox = mailboxType,
                searchQuery = ""
            )
        }
    }

    // ---------- Favoritos, leído / no leído ----------

    fun toggleStar(email: Email) {
        updateEmail(email.id) { it.copy(isStarred = !it.isStarred) }
    }

    fun toggleRead(email: Email) {
        val nowRead = !email.isRead
        updateEmail(email.id) { it.copy(isRead = nowRead) }
        if (!nowRead) {
            // Al marcar como no leído regresamos a la lista (en pantallas compactas)
            _uiState.update { it.copy(isShowingHomepage = true) }
        }
    }

    // ---------- Borrar y mover ----------

    fun deleteEmail(email: Email) {
        updateEmails { emails -> emails.filterNot { it.id == email.id } }
        resetHomeScreenStates()
    }

    fun moveToInbox(email: Email) {
        updateEmail(email.id) { it.copy(mailbox = MailboxType.Inbox) }
        resetHomeScreenStates()
    }

    // ---------- Búsqueda ----------

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    // ---------- Redactar ----------

    fun openComposer(composer: ComposerState = ComposerState()) {
        _uiState.update { it.copy(composer = composer) }
    }

    fun updateComposer(composer: ComposerState) {
        _uiState.update { it.copy(composer = composer) }
    }

    fun closeComposer() {
        _uiState.update { it.copy(composer = null) }
    }

    /** Envía el correo que se está redactando: queda en "Enviados". */
    fun sendEmail() {
        val composer = _uiState.value.composer ?: return
        val email = buildEmail(composer, MailboxType.Sent)
        updateEmails { emails -> listOf(email) + emails.filterNot { it.id == composer.draftId } }
        closeComposer()
        if (composer.draftId != null) {
            // El borrador que se estaba viendo ya no existe
            resetHomeScreenStates()
        }
    }

    /** Guarda lo que se está redactando en "Borradores". */
    fun saveDraft() {
        val composer = _uiState.value.composer ?: return
        val draft = buildEmail(composer, MailboxType.Drafts)
        updateEmails { emails ->
            if (composer.draftId != null && emails.any { it.id == composer.draftId }) {
                emails.map { if (it.id == composer.draftId) draft else it }
            } else {
                listOf(draft) + emails
            }
        }
        closeComposer()
    }

    private fun buildEmail(composer: ComposerState, mailbox: MailboxType): Email =
        Email(
            id = composer.draftId ?: nextId(),
            sender = LocalAccountsDataProvider.defaultAccount,
            mailbox = mailbox,
            createdAt = R.string.email_time_now,
            isRead = true,
            customSubject = composer.subject.trim().ifBlank { null },
            customBody = composer.body.trim(),
            customRecipient = composer.to.trim(),
        )

    private fun nextId(): Long = (allEmails.maxOfOrNull { it.id } ?: 0L) + 1
}
