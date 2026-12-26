// $Id: ContactSelector.java,v 1.1 2004/11/23 04:10:19 jpanico Exp $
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
// MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
// General Public License for more details.
//
// You should have received a copy of the GNU General Public License
// along with this program; if not, write to the Free Software
// Foundation, Inc., 59 Temple Place - Suite 330, Boston, MA  02111-1307, USA.

package org.pixory.pxapplication.pages.composer;

import java.util.Iterator;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IExternalPage;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.bean.EvenOdd;

import org.pixory.pxfoundation.PXIntegerIterator;
import org.pixory.pxfoundation.SZKeyValue;

import org.pixory.pxtapestry.PXExternalPageUtility;
import org.pixory.pxtapestry.PXMultipleSelectionModel;
import org.pixory.pxtapestry.PXMultipleSelectionSource;

import org.pixory.pxapplication.PXApplicationConstants;

/**
 * N.B. this page is _not_ meant to be externally visible. It implements
 * IExternalPage simply so that other pages may communicate with it via URL
 * parameter passing, which is handy for popout links
 *  
 */
public class ContactSelector extends ApplicationComposerPage implements
	IExternalPage
{
	private static final Log LOG = LogFactory.getLog( ContactSelector.class);

	private static final String PAGE_NAME = "ContactSelector";
	private static final String EVENODD_BEAN_NAME = "cellClass";

	private static final SZKeyValue.Comparator NAME_COMPARATOR = new SZKeyValue.Comparator(
		"name",
		false);

	/**
	 * name of the page that launched this ContactSelector
	 */
	private String _sourcePageName;
	private PXMultipleSelectionSource _sourcePage;
	private PXMultipleSelectionModel _contacts;
	private int _numRows = -1;
	private int _rowIndex;
	private int _columnIndex;

	public static String getUrlForPage(String sourcePageName, IRequestCycle cycle)
	{
		String getUrlForPage = null;

		if ((sourcePageName != null) && (cycle != null))
		{
			Object[] someParameters = { sourcePageName };

			getUrlForPage = PXExternalPageUtility.getUrlForExternalPage(
				PAGE_NAME,
				someParameters,
				cycle);
		}
		return getUrlForPage;
	}

	public void activateExternalPage(Object[] parameters, IRequestCycle cycle)
	{
		if (parameters != null)
		{
			if (parameters.length > 0)
			{
				this.setSourcePageName( (String) parameters[0]);
			}
		}
	}

	public String getSourcePageName()
	{
		return _sourcePageName;
	}

	public void setSourcePageName(String sourcePageName)
	{
		_sourcePageName = sourcePageName;
	}

	public PXMultipleSelectionSource getSourcePage()
	{
		PXMultipleSelectionSource getSourcePage = null;
		String aSourcePageName = this.getSourcePageName();

		if (aSourcePageName != null)
		{
			IRequestCycle aCycle = this.getRequestCycle();

			getSourcePage = (PXMultipleSelectionSource) aCycle.getPage( aSourcePageName);
		}
		return getSourcePage;
	}

	public Iterator getRowIterator()
	{
		return new PXIntegerIterator( this.getNumRows());
	}

	public Iterator getColumnIterator()
	{
		return new PXIntegerIterator( this.getNumColumns());
	}

	public void setRowIndex(int rowIndex)
	{
		_rowIndex = rowIndex;

		if ((this.getNumColumns() % 2) == 0)
		{
			this.flipEvenOdd();
		}
	}

	public void setColumnIndex(int columnIndex)
	{
		_columnIndex = columnIndex;
	}

	public int getCurrentCellIndex()
	{
		return _rowIndex * this.getNumColumns() + _columnIndex;
	}

	public boolean getCurrentCellHasValue()
	{
		boolean getCurrentCellHasValue = false;
		int aCurrentCellIndex = this.getCurrentCellIndex();
		PXMultipleSelectionModel someContacts = this.getContacts();

		if ((someContacts != null) && (aCurrentCellIndex >= 0)
			&& (aCurrentCellIndex < someContacts.size()))
		{
			getCurrentCellHasValue = true;
		}

		return getCurrentCellHasValue;
	}

	public PXMultipleSelectionModel.Entry getCurrentContact()
	{
		PXMultipleSelectionModel.Entry getCurrentContact = null;
		int aCurrentCellIndex = this.getCurrentCellIndex();
		PXMultipleSelectionModel someContacts = this.getContacts();

		if ((someContacts != null) && (aCurrentCellIndex >= 0)
			&& (aCurrentCellIndex < someContacts.size()))
		{
			getCurrentContact = (PXMultipleSelectionModel.Entry) someContacts.get( aCurrentCellIndex);
		}
		return getCurrentContact;
	}

	/**
	 * @return contacts ordered alphabetically
	 */
	public PXMultipleSelectionModel getContacts()
	{
		if (_contacts == null)
		{
			PXMultipleSelectionSource aSource = this.getSourcePage();

			if (aSource != null)
			{
				_contacts = aSource.getSelectionModel();
			}
		}
		return _contacts;
	}

	public String getSelectCallbackName()
	{
		String getSelectCallbackName = null;

		PXMultipleSelectionSource aSource = this.getSourcePage();

		if (aSource != null)
		{
			getSelectCallbackName = aSource.getCallbackFunctionName();
		}

		return getSelectCallbackName;
	}

	private int getNumRows()
	{
		if (_numRows == -1)
		{
			_numRows = 0;

			PXMultipleSelectionModel someContacts = this.getContacts();
			if (someContacts != null)
			{
				int anElementCount = someContacts.size();

				_numRows = anElementCount / this.getNumColumns();

				if ((anElementCount % this.getNumColumns()) > 0)
				{
					++_numRows;
				}
			}
		}
		return _numRows;
	}

	private int getNumColumns()
	{
		return PXApplicationConstants.CONTACT_SELECTOR_NUM_COLUMNS;
	}

	private void flipEvenOdd()
	{
		EvenOdd aBean = (EvenOdd) this.getBeans().getBean( EVENODD_BEAN_NAME);
		if (aBean != null)
		{
			aBean.setEven( !aBean.isEven());
		}
	}

	/**
	 * obviously we have to think about rearranging the class hierarchy to make
	 * better sense for this guy
	 */
	public int getPageImageSize()
	{
		return 0;
	}

	public void detach()
	{
		_sourcePageName = null;
		_sourcePage = null;
		_contacts = null;
		_numRows = -1;

		super.detach();
	}
}