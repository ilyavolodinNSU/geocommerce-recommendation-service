package ru.geocommerce.jobs.retail.batch.reader;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.Iterator;

import org.springframework.batch.infrastructure.item.ItemReader;

import de.topobyte.osm4j.core.model.iface.EntityContainer;
import de.topobyte.osm4j.pbf.seq.PbfIterator;

public class OsmEntityReader implements ItemReader<EntityContainer> {
    public final InputStream input;
    public final Iterator<EntityContainer> iterator;

    public OsmEntityReader(String filePath) throws FileNotFoundException {
        this.input = new FileInputStream(filePath);
        this.iterator = new PbfIterator(input, false);
    }
    
    @Override
    public EntityContainer read() {
        return this.iterator.hasNext() ? this.iterator.next() : null;
    }
}
