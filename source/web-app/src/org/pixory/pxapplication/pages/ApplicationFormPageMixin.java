// $Id: ApplicationFormPageMixin.java,v 1.1 2004/11/23 04:10:36 jpanico Exp $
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

package org.pixory.pxapplication.pages;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;
import org.apache.tapestry.IRender;
import org.apache.tapestry.IRequestCycle;
import org.apache.tapestry.valid.RenderString;
import org.apache.tapestry.valid.ValidationDelegate;

/**
 * Since no multiple-inheritance, need to implement this as mixin
 */
public class ApplicationFormPageMixin extends Object implements
	ApplicationFormPage
{
	private static final Log LOG = LogFactory.getLog( ApplicationFormPageMixin.class);

	private static final String VALIDATION_DELEGATE_BEAN_NAME = "validationDelegate";

	private ApplicationPage _page;
	private ValidationDelegate _validationDelegate;

	public ApplicationFormPageMixin(ApplicationPage page)
	{
		_page = page;
	}

	public ValidationDelegate getValidationDelegate()
	{
		if (_validationDelegate == null)
		{
			_validationDelegate = (ValidationDelegate) _page.getBeans().getBean(
				VALIDATION_DELEGATE_BEAN_NAME);
			if (_validationDelegate == null)
			{
				LOG.warn( "couldn't find bean named: "
					+ VALIDATION_DELEGATE_BEAN_NAME);
			}
		}
		return _validationDelegate;
	}

	public String validateFormValues(IRequestCycle cycle)
	{
		String validateFormValues = null;

		ValidationDelegate aValidationDelegate = this.getValidationDelegate();

		if (aValidationDelegate != null)
		{
			IRender anError = aValidationDelegate.getFirstError();

			if (anError instanceof RenderString)
			{
				validateFormValues = ((RenderString) anError).getString();
			}
		}

		return validateFormValues;
	}

	/**
	 * make sure the enclosing page calls this
	 */
	public void detach()
	{
		_validationDelegate = null;
	}
}