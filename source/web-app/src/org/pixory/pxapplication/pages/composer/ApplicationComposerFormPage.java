// $Id: ApplicationComposerFormPage.java,v 1.1 2004/11/23 04:10:34 jpanico Exp $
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
import org.apache.tapestry.valid.ValidationDelegate;

import org.pixory.pxapplication.pages.ApplicationFormPage;
import org.pixory.pxapplication.pages.ApplicationFormPageMixin;

public abstract class ApplicationComposerFormPage
	extends
	ApplicationComposerPage implements ApplicationFormPage
{
	private static final Log LOG = LogFactory.getLog( ApplicationComposerFormPage.class);

	private ApplicationFormPage _formPageMixin = new ApplicationFormPageMixin(
		this);

	public ValidationDelegate getValidationDelegate()
	{
		return _formPageMixin.getValidationDelegate();
	}

	public String validateFormValues(IRequestCycle cycle)
	{
		return _formPageMixin.validateFormValues( cycle);
	}

	public void detach()
	{
		_formPageMixin.detach();

		super.detach();
	}

}