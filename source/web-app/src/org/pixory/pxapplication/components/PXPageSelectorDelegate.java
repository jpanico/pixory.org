// $Id: PXPageSelectorDelegate.java,v 1.2 2005/01/18 15:37:17 jpanico Exp $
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
package org.pixory.pxapplication.components;

import org.apache.tapestry.IRequestCycle;

public interface PXPageSelectorDelegate
{
	/**
	 * @return List of String
	 */
	public String[] getPageLabels(IRequestCycle cycle_);

	public String getSelectedPageLabel(IRequestCycle cycle_);
	
	public void selectPageLabel(String pageName_, IRequestCycle cycle_);

}