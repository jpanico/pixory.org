// $Id: PXInternalInconsistencyException.java,v 1.2 2004/11/16 15:29:37 jpanico
// Exp $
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

package org.pixory.pxfoundation;

/*
 * library or application state has been encountered that should not be possible
 */
public class PXInternalInconsistencyException extends RuntimeException
{

	public PXInternalInconsistencyException(String message)
	{
		super( message);
	}

}