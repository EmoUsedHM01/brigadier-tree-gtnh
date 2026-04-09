package dev.xhyrom.brigo.shadow.tinylog.configuration;

import java.util.Properties;

public interface ConfigurationLoader {
   Properties load() throws Exception;
}
