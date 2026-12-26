// $Id: AlbumFlowEditor.java,v 1.2 2004/11/28 23:33:49 jpanico Exp $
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

package org.pixory.pxapplication.pages.composer;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.form.IPropertySelectionModel;

import org.pixory.pxtapestry.PXEnumeratedSelectionModel;

import org.pixory.pxmodel.PXAlbumContent;
import org.pixory.pxmodel.types.ImageDateSource;
import org.pixory.pxmodel.types.PageOrdering;
import org.pixory.pxmodel.types.PageSortOrdering;

public class AlbumFlowEditor extends EditorComposerPage
{
	private static final Log LOG = LogFactory.getLog( AlbumFlowEditor.class);

	private static final String SUCCESS_MESSAGE_KEY = "save-success-message";
	private static final Object[] IMAGE_DATE_SOURCE_OPTIONS = {
		ImageDateSource.FILE,
		ImageDateSource.METADATA };
	private static final String SOURCE_FILE_LABEL_KEY = "source-file-label";
	private static final String SOURCE_METADATA_LABEL_KEY = "source-metadata-label";

	private static final Object[] PAGE_ORDERING_COMPARATOR_OPTIONS = {
		PageOrdering.IMAGEDATE,
		PageOrdering.FILENAME };
	private static final String ORDERING_IMAGEDATE_LABEL_KEY = "ordering-imagedate-label";
	private static final String ORDERING_FILENAME_LABEL_KEY = "ordering-filename-label";

	private static final Object[] PAGE_SORT_ORDERING_OPTIONS = {
		PageSortOrdering.ASCENDING,
		PageSortOrdering.DESCENDING };
	private static final String SORT_ORDER_ASCENDING_LABEL_KEY = "sort-order-ascending-label";
	private static final String SORT_ORDER_DESCENDING_LABEL_KEY = "sort-order-descending-label";

	private static final String ORDER_METHOD_AUTOMATIC = "automatic";
	private static final String ORDER_METHOD_MANUAL = "manual";
	private static final String[] ORDER_METHOD_OPTIONS = {
		ORDER_METHOD_AUTOMATIC,
		ORDER_METHOD_MANUAL };
	private static final String METHOD_AUTOMATIC_LABEL_KEY = "method-automatic-label";
	private static final String METHOD_MANUAL_LABEL_KEY = "method-manual-label";

	private IPropertySelectionModel _imageDateSourceModel;
	private IPropertySelectionModel _pageOrderingComparatorModel;
	private IPropertySelectionModel _pageSortOrderingModel;
	private IPropertySelectionModel _orderMethodModel;

	public IPropertySelectionModel getImageDateSourceModel()
	{
		if (_imageDateSourceModel == null)
		{
			String dateSourceFileLabel = this.getMessage( SOURCE_FILE_LABEL_KEY);
			String dateSourceMetadataLabel = this.getMessage( SOURCE_METADATA_LABEL_KEY);
			String[] imageDateSourceLabels = new String[] {
				dateSourceFileLabel,
				dateSourceMetadataLabel };

			_imageDateSourceModel = new PXEnumeratedSelectionModel(
				imageDateSourceLabels,
				IMAGE_DATE_SOURCE_OPTIONS);
		}
		return _imageDateSourceModel;
	}

	public IPropertySelectionModel getPageOrderingComparatorModel()
	{
		if (_pageOrderingComparatorModel == null)
		{
			String orderingImageDateLabel = this.getMessage( ORDERING_IMAGEDATE_LABEL_KEY);
			String orderingFileNameLabel = this.getMessage( ORDERING_FILENAME_LABEL_KEY);
			String[] pageOrderingLabels = new String[] {
				orderingImageDateLabel,
				orderingFileNameLabel };

			_pageOrderingComparatorModel = new PXEnumeratedSelectionModel(
				pageOrderingLabels,
				PAGE_ORDERING_COMPARATOR_OPTIONS);
		}
		return _pageOrderingComparatorModel;
	}

	public IPropertySelectionModel getPageSortOrderingModel()
	{
		if (_pageSortOrderingModel == null)
		{
			String sortOrderAscendingLabel = this.getMessage( SORT_ORDER_ASCENDING_LABEL_KEY);
			String sortOrderDescendingLabel = this.getMessage( SORT_ORDER_DESCENDING_LABEL_KEY);
			String[] sortOrderLabels = new String[] {
				sortOrderAscendingLabel,
				sortOrderDescendingLabel };

			_pageSortOrderingModel = new PXEnumeratedSelectionModel(
				sortOrderLabels,
				PAGE_SORT_ORDERING_OPTIONS);
		}
		return _pageSortOrderingModel;
	}

	public IPropertySelectionModel getOrderMethodModel()
	{
		if (_orderMethodModel == null)
		{
			String orderMethodAutomaticLabel = this.getMessage( METHOD_AUTOMATIC_LABEL_KEY);
			String orderMethodManualLabel = this.getMessage( METHOD_MANUAL_LABEL_KEY);
			String[] orderMethodLabels = new String[] {
				orderMethodAutomaticLabel,
				orderMethodManualLabel };

			_orderMethodModel = new PXEnumeratedSelectionModel(
				orderMethodLabels,
				ORDER_METHOD_OPTIONS);
		}
		return _orderMethodModel;
	}

	public String getOrderMethod()
	{
		String getOrderMethod = ORDER_METHOD_AUTOMATIC;
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		if (anAlbumContent != null)
		{
			Boolean anAutoOrdered = anAlbumContent.getAutoOrdered();
			if ((anAutoOrdered != null) && (anAutoOrdered.booleanValue() == true))
			{
				getOrderMethod = ORDER_METHOD_AUTOMATIC;
			}
			else
			{
				getOrderMethod = ORDER_METHOD_MANUAL;
			}
		}
		return getOrderMethod;
	}

	public void setOrderMethod(String orderMethod)
	{
		PXAlbumContent anAlbumContent = this.getAlbumContent();

		try
		{
			if (orderMethod == ORDER_METHOD_AUTOMATIC)
			{
				anAlbumContent.setExternalAutoOrdered( Boolean.TRUE);
			}
			else
			{
				anAlbumContent.setExternalAutoOrdered( Boolean.FALSE);
			}
		}
		catch (Exception anException)
		{
			LOG.warn( null, anException);
		}
	}

	public boolean getOrderMethodSelectionDisabled()
	{
		boolean disabled = false;

		PXAlbumContent anAlbumContent = this.getAlbumContent();
		if (anAlbumContent != null)
		{
			if (anAlbumContent.getAutoOrdered() == Boolean.TRUE)
			{
				disabled = true;
			}
		}
		return disabled;
	}

	public void submitForm(IRequestCycle cycle)
	{
		String anErrorMessage = null;

		if (anErrorMessage == null)
		{
			try
			{
				PXAlbumContent anAlbumContent = this.getAlbumContent();

				if (anAlbumContent != null)
				{
					anAlbumContent.save();

					String message = this.getMessage( SUCCESS_MESSAGE_KEY);

					this.addSuccessMessage( message);
				}
			}
			catch (Exception anException)
			{
				anErrorMessage = anException.toString();
			}
		}

		if (anErrorMessage != null)
		{
			this.addErrorMessage( anErrorMessage);
		}
	}

	public void detach()
	{
		super.detach();
	}

}