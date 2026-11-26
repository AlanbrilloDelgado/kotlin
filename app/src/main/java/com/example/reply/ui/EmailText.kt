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

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.reply.R
import com.example.reply.data.Account
import com.example.reply.data.Email

/*
 * Funciones de ayuda para obtener los textos de un correo, ya sea que vengan de los
 * recursos (correos de ejemplo) o que los haya escrito el usuario en la app.
 */

@Composable
fun Email.subjectText(): String = when {
    customSubject != null -> customSubject
    subject != -1 -> stringResource(subject)
    else -> stringResource(R.string.no_subject)
}

@Composable
fun Email.bodyText(): String = when {
    customBody != null -> customBody
    body != -1 -> stringResource(body)
    else -> ""
}

/** Nombre que se muestra en el encabezado: el remitente o "Para: …" si lo escribió el usuario. */
@Composable
fun Email.headerName(): String {
    val recipient = customRecipient
    return if (recipient != null) {
        val shown = if (recipient.isBlank()) stringResource(R.string.no_recipient) else recipient
        stringResource(R.string.to_recipient, shown)
    } else {
        stringResource(sender.firstName)
    }
}

fun Email.subjectText(context: Context): String = when {
    customSubject != null -> customSubject
    subject != -1 -> context.getString(subject)
    else -> context.getString(R.string.no_subject)
}

fun Email.bodyText(context: Context): String = when {
    customBody != null -> customBody
    body != -1 -> context.getString(body)
    else -> ""
}

fun Account.fullName(context: Context): String =
    context.getString(firstName) + " " + context.getString(lastName)

/** Indica si el correo coincide con el texto buscado (asunto, cuerpo, remitente o destinatario). */
fun Email.matchesQuery(query: String, context: Context): Boolean {
    val q = query.trim()
    if (q.isEmpty()) return true
    return listOf(
        subjectText(context),
        bodyText(context),
        sender.fullName(context),
        context.getString(sender.email),
        customRecipient.orEmpty(),
    ).any { it.contains(q, ignoreCase = true) }
}
