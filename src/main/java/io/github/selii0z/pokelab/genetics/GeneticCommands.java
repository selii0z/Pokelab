package io.github.selii0z.pokelab.genetics;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.network.chat.Component;
public final class GeneticCommands{
    private GeneticCommands(){}
    public static LiteralArgumentBuilder<CommandSourceStack> create(){
        return Commands.literal("genetics").requires(s->s.hasPermission(2)).then(Commands.literal("audit").then(Commands.argument("pokemon",UuidArgument.uuid()).executes(c->{
            var id=UuidArgument.getUuid(c,"pokemon");var ledger=OptimizationLedger.get(c.getSource().getServer());int count=ledger.count(id);
            c.getSource().sendSuccess(()->Component.literal("Pokemon "+id+" | reserved operations: "+count+"/3"),false);
            for(int i=1;i<=count;i++){
                var e=ledger.record(id,i);String row=e==null?"#"+i+" legacy/unknown":"#"+i+" stat="+e.stat()+" IV="+e.before()+"->"+(e.before()+1)+" status="+e.status()+" actor="+e.player()+" tick="+e.tick();
                c.getSource().sendSuccess(()->Component.literal(row),false);
            }
            return 1;
        })));
    }
}
