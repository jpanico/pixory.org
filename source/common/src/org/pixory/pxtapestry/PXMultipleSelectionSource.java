// $Id: PXMultipleSelectionSource.java,v 1.1 2004/11/23 03:47:05 jpanico Exp $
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

package org.pixory.pxtapestry;

/**
 * specifies the contract of a MultipleSelectionModel source page to a
 * MultipleSelectionModel consumer (like the composer.ContactSelector)
 * 
 * In order for the selector widget (consumer) to do it's job, it first needs a
 * selectionModel. Then, on user selection, it will make a javascript callback
 * to the specified function on the source page.
 */
public interface PXMultipleSelectionSource
{

	public PXMultipleSelectionModel getSelectionModel();

	public String getCallbackFunctionName();

}