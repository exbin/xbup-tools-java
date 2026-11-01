/*
 * Copyright (C) ExBin Project, https://exbin.org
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
package org.exbin.xbup.jaguif.document;

import org.exbin.jaguif.document.api.ContextDocument;
import org.exbin.jaguif.document.api.NamedDocument;
import org.exbin.xbup.core.catalog.XBACatalog;
import org.exbin.xbup.jaguif.component.XbupTree;
import org.exbin.xbup.plugin.XBPluginRepository;
import org.jspecify.annotations.NullMarked;

/**
 * XBUP document.
 */
@NullMarked
public interface XbupDocument extends NamedDocument, ContextDocument {

    /**
     * Returns content tree.
     *
     * @return content tree
     */
    XbupTree getXbupTree();

    /**
     * Returns document catalog.
     *
     * @return document catalog
     */
    XBACatalog getCatalog();

    /**
     * Returns plugin repository.
     *
     * @return plugin repository
     */
    XBPluginRepository getPluginRepository();
}
