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

import com.example.reply.data.Email
import com.example.reply.data.MailboxType
import com.example.reply.data.local.LocalEmailsDataProvider

data class ReplyUiState(
    val mailboxes: Map<MailboxType, List<Email>> = emptyMap(),
    val currentMailbox: MailboxType = MailboxType.Inbox,
    val currentSelectedEmail: Email = LocalEmailsDataProvider.defaultEmail,
    val isShowingHomepage: Boolean = true,
    /** Texto escrito en la barra de búsqueda */
    val searchQuery: String = "",
    /** Estado de la ventana para redactar; null cuando está cerrada */
    val composer: ComposerState? = null,
) {
    val currentMailboxEmails: List<Email> by lazy { mailboxes[currentMailbox] ?: emptyList() }

    /** Número de correos sin leer en una bandeja */
    fun unreadCount(mailboxType: MailboxType): Int =
        mailboxes[mailboxType]?.count { !it.isRead } ?: 0
}

/**
 * Contenido de la ventana para redactar un correo.
 * [draftId] es el id del borrador que se está editando, o null si es un correo nuevo.
 */
data class ComposerState(
    val draftId: Long? = null,
    val to: String = "",
    val subject: String = "",
    val body: String = "",
)
