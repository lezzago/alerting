/*
 * Copyright OpenSearch Contributors
 * SPDX-License-Identifier: Apache-2.0
 */

package org.opensearch.alerting.core.ppl

import org.opensearch.commons.utils.recreateObject
import org.opensearch.core.action.ActionListener
import org.opensearch.core.action.ActionResponse
import org.opensearch.sql.commons.transport.ppl.PPLQueryAction
import org.opensearch.sql.commons.transport.ppl.PPLQueryRequest
import org.opensearch.sql.commons.transport.ppl.PPLQueryResponse
import org.opensearch.transport.client.node.NodeClient

/**
 * Transport action plugin interfaces for the SQL/PPL plugin
 */
@Suppress("UNCHECKED_CAST")
object PPLPluginInterface {
    fun executeQuery(
        client: NodeClient,
        request: PPLQueryRequest,
        listener: ActionListener<PPLQueryResponse>,
    ) {
        val wrappedListener = object : ActionListener<ActionResponse> {
            override fun onResponse(response: ActionResponse) {
                val recreated = recreateObject(response) { PPLQueryResponse(it) }
                listener.onResponse(recreated)
            }

            override fun onFailure(exception: Exception) {
                listener.onFailure(exception)
            }
        } as ActionListener<PPLQueryResponse>

        client.execute(
            PPLQueryAction.INSTANCE,
            request,
            wrappedListener
        )
    }
}
