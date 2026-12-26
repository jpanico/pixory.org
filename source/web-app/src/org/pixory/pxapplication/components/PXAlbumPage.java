// $Id: PXAlbumPage.java,v 1.1 2004/11/23 04:10:34 jpanico Exp $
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

package org.pixory.pxapplication.components;

import org.apache.tapestry.IPage;
import org.apache.tapestry.IRequestCycle;

/**
 * pages that are linked to through PXAlbumPageService
 */
public interface PXAlbumPage extends IPage
{

	public void activateAlbumPage(
		String albumId_,
		Integer albumPageNumber_,
		IRequestCycle cycle_);

}