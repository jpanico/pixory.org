// $Id: PXApplicationName.java,v 1.1 2004/11/23 03:47:03 jpanico Exp $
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

package org.pixory.pxfoundation;

/**
 * The application-wide name should be available to all layers of the
 * application, because it can be handy for looking up resources, etc. Because
 * there are multiple potential entry points for the app (stand-alone, or inside
 * an app server), you don't necessarily have control over the main, etc. This
 * is the most robust solution I could think of.
 */
public class PXApplicationName extends Object
{

	public static final String NAME = "Pixory";

	private PXApplicationName()
	{
	}

}