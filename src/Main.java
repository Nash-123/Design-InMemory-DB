import database.InMemoryDatabase;

public class Main {
    public static void main(String[] args) {
        InMemoryDatabase db = new InMemoryDatabase(); // LEVEL 1
        System.out.println( db.setOrInc("user:1", "score", 10) );
        System.out.println( db.setOrInc("user:1", "score", 5) );
        System.out.println( db.get("user:1", "score") );
        System.out.println( db.delete("user:1", "score") );
        System.out.println( db.get("user:1", "score") );
        // LEVEL 2
        db.setOrInc("user:1", "score", 15);
        db.setOrInc("user:2", "score", 15);
        db.setOrInc("user:3", "score", 20);
        System.out.println( db.fetch("score", 15) );
        // LEVEL 3 - TTL
        System.out.println( db.setOrIncWithTtl( "user:10", "coins", 100, 100, 20 ) );
        // VALID (110 <= 120)
        System.out.println( db.get( "user:10", "coins", 110 ) );
        // EXPIRED (130 > 120)
        System.out.println( db.get( "user:10", "coins", 130 ) );
        // Increment before expiry
        System.out.println( db.setOrIncWithTtl( "user:10", "coins", 50, 115, 30 ) );
        // Should now be: // value = 150 // expiry = 145
        System.out.println( db.get( "user:10", "coins", 140 ) ); // Expired again
        System.out.println( db.get( "user:10", "coins", 150 ) );



        // LEVEL 4 - BACKUP & RESTORE
        // create fresh ttl entry
        System.out.println( db.setOrIncWithTtl( "user:50", "gold", 500, 100, 50 ) );
        // current state: // gold = 500 // expiry = 150 // take backup
        int backup1 = db.backup();
        System.out.println( "Backup ID: " + backup1 );
        // modify current database
        System.out.println( db.setOrIncWithTtl( "user:50", "gold", 200, 120, 50 ) );
        // current state becomes: // gold = 700 // expiry = 170
        System.out.println( db.get( "user:50", "gold", 130 ) );
        // restore old snapshot
        db.restore(backup1); // after restore: // should revert back to: // gold = 500 // expiry = 150
        System.out.println( db.get( "user:50", "gold", 130 ) ); // should expire after 150
        System.out.println( db.get( "user:50", "gold", 160 ) ); // test deletion after restore
        System.out.println( db.delete( "user:1", "score" ) ); // restore again
        db.restore(backup1);
        // verify restored snapshot unaffected
        System.out.println( db.get( "user:50", "gold", 140 ) );



    }
}
