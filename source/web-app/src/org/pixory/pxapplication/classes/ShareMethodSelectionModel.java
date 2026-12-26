// $Id: ShareMethodSelectionModel.java,v 1.1 2004/11/23 04:10:37 jpanico Exp $
//
// Pixory - the personal image server
// Copyright 2004-2005 Joe Panico
//
// This program is free software; you can redistribute it and/or modify
// it under the terms of the GNU General Public License, version 2, as
// published by the Free Software Foundation.
//
// This program is distributed in the hope that it will be useful, but
// WITHOUT ANY WARRANTY; without even the implied warranty of
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA 02111-1307, USA.
package org.pixory.pxapplication.classes;

import java.util.Locale;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

import org.pixory.pxfoundation.PXStringBundle;

import org.pixory.pxtapestry.PXEnumeratedSelectionModel;

import org.pixory.pxmodel.PXShareMethod;

public class ShareMethodSelectionModel extends PXEnumeratedSelectionModel
{
	private static final Log LOG = LogFactory.getLog( ShareMethodSelectionModel.class);

	private static final String[] LABEL_KEYS = {
		"share-public-label",
		"share-url-label",
		"share-list-label",
		"share-private-label" };

	private static final Object[] OPTIONS = {
		PXShareMethod.PUBLIC.getName(),
		PXShareMethod.URL.getName(),
		PXShareMethod.LIST.getName(),
		PXShareMethod.PRIVATE.getName() };

	public static ShareMethodSelectionModel createModel(Locale locale_)
	{
		ShareMethodSelectionModel createModel = null;

		if (locale_ != null)
		{
			PXStringBundle strings = getStrings( locale_);
			if (strings != null)
			{
				String[] labels = new String[LABEL_KEYS.length];
				for (int i = 0; i < labels.length; i++)
				{
					labels[i] = strings.getString( LABEL_KEYS[i]);
				}

				createModel = new ShareMethodSelectionModel( labels, OPTIONS);
			}
		}
		return createModel;
	}

	private ShareMethodSelectionModel(String[] labels_, Object[] options_)
	{
		super( labels_, options_);
	}

	private static PXStringBundle getStrings(Locale locale_)
	{
		return PXStringBundle.getBundle( ShareMethodSelectionModel.class, locale_);
	}
}