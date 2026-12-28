package com.uimpathway;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class UimPathwayPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(UimPathwayPlugin.class);
		RuneLite.main(args);
	}
}
